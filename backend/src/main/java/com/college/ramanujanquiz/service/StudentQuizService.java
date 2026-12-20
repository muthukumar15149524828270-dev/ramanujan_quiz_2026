package com.college.ramanujanquiz.service;

import com.college.ramanujanquiz.dto.*;
import com.college.ramanujanquiz.entity.*;
import com.college.ramanujanquiz.exception.ApiException;
import com.college.ramanujanquiz.repository.*;
import com.college.ramanujanquiz.security.JwtService;
import com.college.ramanujanquiz.security.StudentAttemptAuth;
import com.college.ramanujanquiz.util.RegisterNumberNormalizer;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class StudentQuizService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final StudentRepository studentRepository;
    private final QuizAttemptRepository attemptRepository;
    private final StudentAnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final CertificateRepository certificateRepository;
    private final QuizSettingsRepository settingsRepository;
    private final QuestionCacheService questionCacheService;
    private final JwtService jwtService;

    public StudentQuizService(StudentRepository studentRepository,
                              QuizAttemptRepository attemptRepository,
                              StudentAnswerRepository answerRepository,
                              QuestionRepository questionRepository,
                              OptionRepository optionRepository,
                              CertificateRepository certificateRepository,
                              QuizSettingsRepository settingsRepository,
                              QuestionCacheService questionCacheService,
                              JwtService jwtService) {
        this.studentRepository = studentRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.certificateRepository = certificateRepository;
        this.settingsRepository = settingsRepository;
        this.questionCacheService = questionCacheService;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public QuizSettings getSettings() {
        return settingsRepository.findById(1).orElseGet(() -> {
            QuizSettings s = new QuizSettings();
            s.setId(1);
            return s;
        });
    }

    @Transactional(readOnly = true)
    public PublicQuizInfoResponse getPublicInfo() {
        QuizSettings s = getSettings();
        int totalQ = questionCacheService.getPublicQuestions(s.getQuestionSet()).size();
        return new PublicQuizInfoResponse(
                s.getCollegeName(),
                s.getEventTitle(),
                s.getEventSubtitle(),
                s.getEventDate(),
                s.getQuestionSet(),
                totalQ,
                totalQ,
                s.getDurationMinutes(),
                s.getPassingScoreExclusive() + 1,
                s.isRegistrationEnabled(),
                s.isQuizOpen(),
                s.isAnswerKeyVisible()
        );
    }

    @Transactional
    public QuizSessionResponse registerAndStart(RegisterRequest req, String clientIp, String userAgent) {
        QuizSettings settings = getSettings();
        if (!settings.isRegistrationEnabled()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "REGISTRATION_CLOSED",
                    "Registration is currently closed by the administrator.");
        }
        if (!settings.isQuizOpen()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "QUIZ_CLOSED",
                    "The quiz is currently closed. Please wait for the coordinator to open it.");
        }

        String normalizedRegNo = RegisterNumberNormalizer.normalize(req.registerNumber());
        if (normalizedRegNo.length() < 3) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REGISTER_NUMBER",
                    "Please enter a valid register number.");
        }

        if (studentRepository.existsByRegisterNumber(normalizedRegNo)) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_REGISTER_NUMBER",
                    "Register number '" + normalizedRegNo + "' has already been registered. Only ONE attempt is permitted per student.");
        }

        List<QuestionPublicDto> questions = questionCacheService.getPublicQuestions(settings.getQuestionSet());
        if (questions.isEmpty()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "NO_QUESTIONS",
                    "Quiz questions are not available yet. Please contact the coordinator.");
        }

        Student student = new Student();
        student.setFullName(req.fullName().trim());
        student.setRegisterNumber(normalizedRegNo);
        student.setYearOfStudy(req.yearOfStudy().trim());
        student.setDepartment(req.department().trim());

        try {
            student = studentRepository.saveAndFlush(student);
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_REGISTER_NUMBER",
                    "Register number '" + normalizedRegNo + "' has already been registered. Only ONE attempt is permitted per student.");
        }

        Instant now = Instant.now();
        Instant expiresAt = now.plus(settings.getDurationMinutes(), ChronoUnit.MINUTES);

        QuizAttempt attempt = new QuizAttempt();
        attempt.setStudent(student);
        attempt.setQuestionSet(settings.getQuestionSet());
        attempt.setStatus(AttemptStatus.IN_PROGRESS);
        attempt.setStartedAt(now);
        attempt.setExpiresAt(expiresAt);
        attempt.setLastHeartbeatAt(now);
        attempt.setTotalQuestions(questions.size());
        attempt.setUnansweredCount(questions.size());
        attempt.setClientIp(truncate(clientIp, 64));
        attempt.setUserAgent(truncate(userAgent, 512));
        attempt = attemptRepository.saveAndFlush(attempt);

        JwtService.TokenResult token = jwtService.generateStudentToken(attempt.getId(), student.getId(), normalizedRegNo);

        return new QuizSessionResponse(
                attempt.getId(),
                attempt.getAttemptUid().toString(),
                token.token(),
                student.getFullName(),
                student.getRegisterNumber(),
                student.getYearOfStudy(),
                student.getDepartment(),
                attempt.getStatus().name(),
                attempt.getStartedAt(),
                attempt.getExpiresAt(),
                now,
                questions.size(),
                settings.getDurationMinutes(),
                questions,
                Map.of()
        );
    }

    @Transactional(readOnly = true)
    public QuizSessionResponse getSession(StudentAttemptAuth auth) {
        QuizAttempt attempt = attemptRepository.findByIdWithStudent(auth.attemptId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ATTEMPT_NOT_FOUND", "Quiz attempt not found."));
        verifyOwnership(attempt, auth);

        QuizSettings settings = getSettings();
        List<QuestionPublicDto> questions = questionCacheService.getPublicQuestions(attempt.getQuestionSet());
        List<StudentAnswer> saved = answerRepository.findByAttemptIdWithQuestion(attempt.getId());
        Map<Long, String> savedMap = new LinkedHashMap<>();
        for (StudentAnswer sa : saved) {
            if (sa.getSelectedOptionKey() != null) {
                savedMap.put(sa.getQuestion().getId(), sa.getSelectedOptionKey());
            }
        }

        Student s = attempt.getStudent();
        return new QuizSessionResponse(
                attempt.getId(),
                attempt.getAttemptUid().toString(),
                null,
                s.getFullName(),
                s.getRegisterNumber(),
                s.getYearOfStudy(),
                s.getDepartment(),
                attempt.getStatus().name(),
                attempt.getStartedAt(),
                attempt.getExpiresAt(),
                Instant.now(),
                attempt.getTotalQuestions(),
                settings.getDurationMinutes(),
                questions,
                savedMap
        );
    }

    @Transactional
    public SaveAnswerResponse saveAnswer(StudentAttemptAuth auth, SaveAnswerRequest req) {
        QuizAttempt attempt = attemptRepository.findByIdForUpdate(auth.attemptId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ATTEMPT_NOT_FOUND", "Quiz attempt not found."));
        verifyOwnership(attempt, auth);

        Instant now = Instant.now();
        if (attempt.getStatus() == AttemptStatus.SUBMITTED) {
            throw new ApiException(HttpStatus.CONFLICT, "ATTEMPT_ALREADY_SUBMITTED",
                    "This quiz attempt has already been submitted.");
        }
        if (now.isAfter(attempt.getExpiresAt())) {
            finalizeAttemptLocked(attempt, SubmissionReason.TIMEOUT, now);
            throw new ApiException(HttpStatus.CONFLICT, "ATTEMPT_EXPIRED",
                    "Quiz time has expired. Your saved answers have been submitted.");
        }

        Question question = questionRepository.findById(req.questionId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_QUESTION", "Question not found."));

        Option selectedOpt = null;
        if (req.selectedOptionKey() != null && !req.selectedOptionKey().isBlank()) {
            String key = req.selectedOptionKey().trim().toUpperCase();
            selectedOpt = optionRepository.findByQuestionIdOrderBySortOrderAsc(question.getId()).stream()
                    .filter(o -> key.equals(o.getOptionKey()))
                    .findFirst()
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_OPTION", "Option not found for question."));
        }

        StudentAnswer answer = answerRepository.findByAttemptIdAndQuestionId(attempt.getId(), question.getId())
                .orElseGet(() -> {
                    StudentAnswer na = new StudentAnswer();
                    na.setAttempt(attempt);
                    na.setQuestion(question);
                    return na;
                });

        answer.setSelectedOption(selectedOpt);
        answer.setSelectedOptionKey(selectedOpt != null ? selectedOpt.getOptionKey() : null);
        answerRepository.save(answer);

        attempt.setLastHeartbeatAt(now);
        attemptRepository.save(attempt);

        return new SaveAnswerResponse(
                question.getId(),
                answer.getSelectedOptionKey(),
                now,
                now
        );
    }

    /**
     * Idempotent, pessimistic-locked finalization.
     * Even if MANUAL, TIMEOUT, TAB_SWITCH, and NAVIGATION arrive simultaneously,
     * only the first transaction computes the score and persists SUBMITTED state.
     */
    @Transactional
    public QuizResultResponse submitQuiz(StudentAttemptAuth auth, SubmissionReason reason) {
        QuizAttempt attempt = attemptRepository.findByIdForUpdate(auth.attemptId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ATTEMPT_NOT_FOUND", "Quiz attempt not found."));
        verifyOwnership(attempt, auth);

        Instant now = Instant.now();
        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS) {
            SubmissionReason effectiveReason = reason != null ? reason : SubmissionReason.MANUAL;
            if (now.isAfter(attempt.getExpiresAt()) && effectiveReason == SubmissionReason.MANUAL) {
                effectiveReason = SubmissionReason.TIMEOUT;
            }
            finalizeAttemptLocked(attempt, effectiveReason, now);
        }

        return buildResultResponse(attempt);
    }

    @Transactional(readOnly = true)
    public QuizResultResponse getResult(StudentAttemptAuth auth) {
        QuizAttempt attempt = attemptRepository.findByIdWithStudent(auth.attemptId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ATTEMPT_NOT_FOUND", "Quiz attempt not found."));
        verifyOwnership(attempt, auth);

        if (attempt.getStatus() != AttemptStatus.SUBMITTED) {
            throw new ApiException(HttpStatus.CONFLICT, "ATTEMPT_NOT_SUBMITTED",
                    "Quiz attempt has not been submitted yet.");
        }
        return buildResultResponse(attempt);
    }

    @Transactional
    public void heartbeat(StudentAttemptAuth auth) {
        attemptRepository.findByIdWithStudent(auth.attemptId()).ifPresent(attempt -> {
            if (attempt.getStudent().getId().equals(auth.studentId()) && attempt.getStatus() == AttemptStatus.IN_PROGRESS) {
                attempt.setLastHeartbeatAt(Instant.now());
                attemptRepository.save(attempt);
            }
        });
    }

    /** Automatically finalizes any abandoned attempts past their expiry timestamp. */
    @Scheduled(fixedDelay = 30_000L)
    @Transactional
    public void autoSubmitExpiredAttempts() {
        Instant now = Instant.now();
        List<QuizAttempt> expired = attemptRepository.findExpiredInProgress(now.minusSeconds(10));
        for (QuizAttempt a : expired) {
            attemptRepository.findByIdForUpdate(a.getId()).ifPresent(locked -> {
                if (locked.getStatus() == AttemptStatus.IN_PROGRESS && now.isAfter(locked.getExpiresAt())) {
                    finalizeAttemptLocked(locked, SubmissionReason.TIMEOUT, now);
                }
            });
        }
    }

    private void finalizeAttemptLocked(QuizAttempt attempt, SubmissionReason reason, Instant now) {
        QuizSettings settings = getSettings();
        Map<Long, String> correctKeys = questionCacheService.getCorrectOptionKeys(attempt.getQuestionSet());
        int totalQuestions = correctKeys.size();

        List<StudentAnswer> answers = answerRepository.findByAttemptIdWithQuestion(attempt.getId());
        int correct = 0;
        int wrong = 0;
        Set<Long> answeredQids = new HashSet<>();

        for (StudentAnswer sa : answers) {
            String chosen = sa.getSelectedOptionKey();
            if (chosen == null || chosen.isBlank()) {
                continue;
            }
            Long qid = sa.getQuestion().getId();
            if (!correctKeys.containsKey(qid) || !answeredQids.add(qid)) {
                continue;
            }
            if (chosen.equals(correctKeys.get(qid))) {
                correct++;
            } else {
                wrong++;
            }
        }

        int unanswered = Math.max(0, totalQuestions - correct - wrong);
        int score = correct; // 1 mark correct, 0 wrong, 0 unanswered
        boolean qualified = score > settings.getPassingScoreExclusive(); // Strictly 21–25 qualify

        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(now);
        attempt.setSubmissionReason(reason);
        attempt.setTotalQuestions(totalQuestions);
        attempt.setCorrectCount(correct);
        attempt.setWrongCount(wrong);
        attempt.setUnansweredCount(unanswered);
        attempt.setScore(score);
        attempt.setQualified(qualified);
        attempt.setLastHeartbeatAt(now);
        attemptRepository.saveAndFlush(attempt);

        if (qualified && certificateRepository.findByAttemptId(attempt.getId()).isEmpty()) {
            Certificate cert = new Certificate();
            cert.setAttempt(attempt);
            cert.setStudent(attempt.getStudent());
            cert.setScoreSnapshot(score);
            cert.setCertificateCode(generateCertificateCode());
            certificateRepository.saveAndFlush(cert);
        }
    }

    private QuizResultResponse buildResultResponse(QuizAttempt attempt) {
        Student s = attempt.getStudent();
        QuizSettings settings = getSettings();
        String certCode = certificateRepository.findByAttemptId(attempt.getId())
                .map(Certificate::getCertificateCode)
                .orElse(null);

        boolean eligible = attempt.isQualified() && attempt.getScore() > settings.getPassingScoreExclusive();
        return new QuizResultResponse(
                attempt.getId(),
                attempt.getAttemptUid().toString(),
                s.getFullName(),
                s.getRegisterNumber(),
                s.getDepartment(),
                s.getYearOfStudy(),
                attempt.getTotalQuestions(),
                attempt.getCorrectCount(),
                attempt.getWrongCount(),
                attempt.getUnansweredCount(),
                attempt.getScore(),
                attempt.getTotalQuestions(),
                eligible,
                eligible ? "Qualified" : "Not Qualified",
                attempt.getSubmissionReason() != null ? attempt.getSubmissionReason().name() : null,
                attempt.getStartedAt(),
                attempt.getSubmittedAt(),
                eligible,
                eligible ? certCode : null,
                settings.isAnswerKeyVisible() && !settings.isQuizOpen()
        );
    }

    private void verifyOwnership(QuizAttempt attempt, StudentAttemptAuth auth) {
        if (!attempt.getStudent().getId().equals(auth.studentId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "You cannot access another student's attempt.");
        }
    }

    public static SubmissionReason parseReason(String raw) {
        if (raw == null || raw.isBlank()) {
            return SubmissionReason.MANUAL;
        }
        try {
            return SubmissionReason.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return SubmissionReason.MANUAL;
        }
    }

    private String generateCertificateCode() {
        StringBuilder sb = new StringBuilder("RMQ2026-");
        for (int i = 0; i < 8; i++) {
            sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }

    private String truncate(String val, int maxLen) {
        if (val == null) return null;
        return val.length() <= maxLen ? val : val.substring(0, maxLen);
    }
}
