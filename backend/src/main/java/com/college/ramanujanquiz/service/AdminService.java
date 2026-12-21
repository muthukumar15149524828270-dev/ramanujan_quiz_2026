package com.college.ramanujanquiz.service;

import com.college.ramanujanquiz.dto.*;
import com.college.ramanujanquiz.entity.*;
import com.college.ramanujanquiz.exception.ApiException;
import com.college.ramanujanquiz.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class AdminService {
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneId.of("Asia/Kolkata"));

    private final StudentRepository studentRepository;
    private final QuizAttemptRepository attemptRepository;
    private final CertificateRepository certificateRepository;
    private final QuestionRepository questionRepository;
    private final QuizSettingsRepository settingsRepository;
    private final QuestionCacheService questionCacheService;

    public AdminService(StudentRepository studentRepository,
                        QuizAttemptRepository attemptRepository,
                        CertificateRepository certificateRepository,
                        QuestionRepository questionRepository,
                        QuizSettingsRepository settingsRepository,
                        QuestionCacheService questionCacheService) {
        this.studentRepository = studentRepository;
        this.attemptRepository = attemptRepository;
        this.certificateRepository = certificateRepository;
        this.questionRepository = questionRepository;
        this.settingsRepository = settingsRepository;
        this.questionCacheService = questionCacheService;
    }

    @Transactional(readOnly = true)
    public AdminDashboardStatsDto getStats() {
        QuizSettings settings = getSettingsEntity();
        long totalReg = studentRepository.count();
        Instant activeCutoff = Instant.now().minus(2, ChronoUnit.MINUTES);
        long activeNow = attemptRepository.countByStatusAndLastHeartbeatAtAfter(AttemptStatus.IN_PROGRESS, activeCutoff);
        long inProgressTotal = attemptRepository.countByStatus(AttemptStatus.IN_PROGRESS);
        long completed = attemptRepository.countByStatus(AttemptStatus.SUBMITTED);
        long qualified = attemptRepository.countByStatusAndQualifiedTrue(AttemptStatus.SUBMITTED);
        long nonQualified = attemptRepository.countByStatusAndQualifiedFalse(AttemptStatus.SUBMITTED);
        Double avg = attemptRepository.findAverageScore();
        Integer highest = attemptRepository.findHighestScore();
        int maxMarks = questionCacheService.getPublicQuestions(settings.getQuestionSet()).size();

        return new AdminDashboardStatsDto(
                totalReg,
                activeNow,
                inProgressTotal,
                completed,
                qualified,
                nonQualified,
                avg != null ? Math.round(avg * 100.0) / 100.0 : 0.0,
                highest != null ? highest : 0,
                maxMarks,
                settings.isRegistrationEnabled(),
                settings.isQuizOpen(),
                settings.isAnswerKeyVisible(),
                settings.getTemplateFilename() != null && !settings.getTemplateFilename().isBlank(),
                studentRepository.findDistinctDepartments(),
                studentRepository.findDistinctYears()
        );
    }

    @Transactional(readOnly = true)
    public List<AdminStudentRowDto> listStudents(String search, String department, String yearOfStudy,
                                                 String statusStr, Boolean qualified) {
        String s = blankToNull(search);
        String d = blankToNull(department);
        String y = blankToNull(yearOfStudy);
        AttemptStatus status = null;
        if (statusStr != null && !statusStr.isBlank()) {
            try {
                status = AttemptStatus.valueOf(statusStr.trim().toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }

        String searchLower = s != null ? s.toLowerCase(Locale.ROOT) : null;
        final AttemptStatus statusFilter = status;

        List<QuizAttempt> attempts = attemptRepository.findAllWithStudentOrdered().stream()
                .filter(a -> {
                    Student st = a.getStudent();
                    if (searchLower != null) {
                        boolean regMatch = st.getRegisterNumber() != null
                                && st.getRegisterNumber().toLowerCase(Locale.ROOT).contains(searchLower);
                        boolean nameMatch = st.getFullName() != null
                                && st.getFullName().toLowerCase(Locale.ROOT).contains(searchLower);
                        if (!regMatch && !nameMatch) return false;
                    }
                    if (d != null && (st.getDepartment() == null || !st.getDepartment().equalsIgnoreCase(d))) {
                        return false;
                    }
                    if (y != null && (st.getYearOfStudy() == null || !st.getYearOfStudy().equalsIgnoreCase(y))) {
                        return false;
                    }
                    if (statusFilter != null && a.getStatus() != statusFilter) {
                        return false;
                    }
                    if (qualified != null && a.isQualified() != qualified) {
                        return false;
                    }
                    return true;
                })
                .toList();
        Map<Long, String> certCodes = new HashMap<>();
        certificateRepository.findAll().forEach(c -> certCodes.put(c.getAttempt().getId(), c.getCertificateCode()));

        return attempts.stream().map(a -> {
            Student st = a.getStudent();
            return new AdminStudentRowDto(
                    a.getId(),
                    st.getRegisterNumber(),
                    st.getFullName(),
                    st.getDepartment(),
                    st.getYearOfStudy(),
                    a.getStatus().name(),
                    a.getCorrectCount(),
                    a.getWrongCount(),
                    a.getUnansweredCount(),
                    a.getScore(),
                    a.getTotalQuestions(),
                    a.isQualified(),
                    a.getSubmissionReason() != null ? a.getSubmissionReason().name() : null,
                    a.getStartedAt(),
                    a.getSubmittedAt(),
                    a.getLastHeartbeatAt(),
                    certCodes.get(a.getId())
            );
        }).toList();
    }

    @Transactional(readOnly = true)
    public byte[] exportCsv(String search, String department, String yearOfStudy, String status, Boolean qualified) {
        List<AdminStudentRowDto> rows = listStudents(search, department, yearOfStudy, status, qualified);
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF'); // UTF-8 BOM for clean Excel opening on Windows
        sb.append("Register Number,Student Name,Department,Year,Status,Correct,Wrong,Unanswered,Score,Total,Qualification,Submission Reason,Started At (IST),Submitted At (IST),Certificate ID\n");
        for (AdminStudentRowDto r : rows) {
            sb.append(csv(r.registerNumber())).append(',')
              .append(csv(r.fullName())).append(',')
              .append(csv(r.department())).append(',')
              .append(csv(r.yearOfStudy())).append(',')
              .append(csv(r.status())).append(',')
              .append(r.correctAnswers()).append(',')
              .append(r.wrongAnswers()).append(',')
              .append(r.unansweredQuestions()).append(',')
              .append(r.score()).append(',')
              .append(r.totalQuestions()).append(',')
              .append(csv(r.status().equals("SUBMITTED") ? (r.qualified() ? "Qualified" : "Not Qualified") : "In Progress")).append(',')
              .append(csv(r.submissionReason())).append(',')
              .append(csv(r.startedAt() != null ? TS_FMT.format(r.startedAt()) : "")).append(',')
              .append(csv(r.submittedAt() != null ? TS_FMT.format(r.submittedAt()) : "")).append(',')
              .append(csv(r.certificateCode()))
              .append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Transactional(readOnly = true)
    public byte[] exportExcel(String search, String department, String yearOfStudy, String status, Boolean qualified) {
        List<AdminStudentRowDto> rows = listStudents(search, department, yearOfStudy, status, qualified);
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Ramanujan Quiz 2026 Results");

            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            String[] headers = {
                    "Register Number", "Student Name", "Department", "Year", "Status",
                    "Correct", "Wrong", "Unanswered", "Score", "Max Marks",
                    "Qualification", "Submission Reason", "Started At (IST)", "Submitted At (IST)", "Certificate ID"
            };
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (AdminStudentRowDto r : rows) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(r.registerNumber());
                row.createCell(1).setCellValue(r.fullName());
                row.createCell(2).setCellValue(r.department());
                row.createCell(3).setCellValue(r.yearOfStudy());
                row.createCell(4).setCellValue(r.status());
                row.createCell(5).setCellValue(r.correctAnswers());
                row.createCell(6).setCellValue(r.wrongAnswers());
                row.createCell(7).setCellValue(r.unansweredQuestions());
                row.createCell(8).setCellValue(r.score());
                row.createCell(9).setCellValue(r.totalQuestions());
                row.createCell(10).setCellValue(r.status().equals("SUBMITTED") ? (r.qualified() ? "Qualified" : "Not Qualified") : "In Progress");
                row.createCell(11).setCellValue(r.submissionReason() != null ? r.submissionReason() : "");
                row.createCell(12).setCellValue(r.startedAt() != null ? TS_FMT.format(r.startedAt()) : "");
                row.createCell(13).setCellValue(r.submittedAt() != null ? TS_FMT.format(r.submittedAt()) : "");
                row.createCell(14).setCellValue(r.certificateCode() != null ? r.certificateCode() : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "EXCEL_EXPORT_FAILED", "Failed to generate Excel report.");
        }
    }

    @Transactional(readOnly = true)
    public List<AdminQuestionDto> listQuestions() {
        return questionRepository.findAllWithOptionsOrdered().stream()
                .map(this::toAdminQuestionDto)
                .toList();
    }

    @Transactional
    public AdminQuestionDto updateQuestion(Long id, UpdateQuestionRequest req) {
        Question q = questionRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "QUESTION_NOT_FOUND", "Question not found."));

        long correctCount = req.options().stream().filter(UpdateQuestionRequest.OptionInput::correct).count();
        if (correctCount != 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CORRECT_COUNT",
                    "Exactly one option must be marked as the correct answer.");
        }

        q.setQuestionNumber(req.questionNumber());
        q.setSectionTitle(req.sectionTitle());
        q.setQuestionText(req.questionText().trim());
        q.setMarks(req.marks());
        q.setActive(req.active());

        // Update options in place by optionKey to satisfy unique indexes cleanly
        Map<String, Option> existingByKey = new HashMap<>();
        for (Option opt : q.getOptions()) {
            existingByKey.put(opt.getOptionKey(), opt);
        }
        // Reset correct flags first so partial unique index on (question_id) WHERE is_correct = true never conflicts
        for (Option opt : q.getOptions()) {
            opt.setCorrect(false);
        }
        questionRepository.flush();

        for (UpdateQuestionRequest.OptionInput input : req.options()) {
            String key = input.optionKey().trim().toUpperCase();
            Option opt = existingByKey.get(key);
            if (opt == null) {
                opt = new Option();
                opt.setQuestion(q);
                opt.setOptionKey(key);
                q.getOptions().add(opt);
            }
            opt.setOptionText(input.optionText().trim());
            opt.setSortOrder(input.sortOrder());
            opt.setCorrect(input.correct());
        }

        q = questionRepository.saveAndFlush(q);
        questionCacheService.evictAll();
        return toAdminQuestionDto(q);
    }

    @Transactional(readOnly = true)
    public QuizSettingsDto getSettings() {
        return toSettingsDto(getSettingsEntity());
    }

    @Transactional
    public QuizSettingsDto updateSettings(QuizSettingsDto req) {
        QuizSettings s = getSettingsEntity();
        s.setCollegeName(req.collegeName());
        s.setEventTitle(req.eventTitle());
        s.setEventSubtitle(req.eventSubtitle());
        s.setEventDate(req.eventDate());
        s.setDurationMinutes(Math.max(1, Math.min(180, req.durationMinutes())));
        s.setPassingScoreExclusive(Math.max(0, req.passingScoreExclusive()));
        s.setRegistrationEnabled(req.registrationEnabled());
        s.setQuizOpen(req.quizOpen());
        s.setAnswerKeyVisible(req.answerKeyVisible());

        s.setCertNameXPct(clamp01(req.certNameXPct()));
        s.setCertNameYPct(clamp01(req.certNameYPct()));
        s.setCertNameFontSize(clampFont(req.certNameFontSize()));
        s.setCertRegXPct(clamp01(req.certRegXPct()));
        s.setCertRegYPct(clamp01(req.certRegYPct()));
        s.setCertRegFontSize(clampFont(req.certRegFontSize()));
        s.setCertShowRegNo(req.certShowRegNo());
        s.setCertDeptXPct(clamp01(req.certDeptXPct()));
        s.setCertDeptYPct(clamp01(req.certDeptYPct()));
        s.setCertDeptFontSize(clampFont(req.certDeptFontSize()));
        s.setCertShowDept(req.certShowDept());
        s.setCertScoreXPct(clamp01(req.certScoreXPct()));
        s.setCertScoreYPct(clamp01(req.certScoreYPct()));
        s.setCertScoreFontSize(clampFont(req.certScoreFontSize()));
        s.setCertShowScore(req.certShowScore());
        s.setCertEventXPct(clamp01(req.certEventXPct()));
        s.setCertEventYPct(clamp01(req.certEventYPct()));
        s.setCertEventFontSize(clampFont(req.certEventFontSize()));
        s.setCertShowEvent(req.certShowEvent());
        s.setCertDateXPct(clamp01(req.certDateXPct()));
        s.setCertDateYPct(clamp01(req.certDateYPct()));
        s.setCertDateFontSize(clampFont(req.certDateFontSize()));
        s.setCertShowDate(req.certShowDate());
        s.setCertIdXPct(clamp01(req.certIdXPct()));
        s.setCertIdYPct(clamp01(req.certIdYPct()));
        s.setCertIdFontSize(clampFont(req.certIdFontSize()));
        s.setCertShowId(req.certShowId());
        if (req.certTextColorHex() != null && req.certTextColorHex().matches("^#[0-9A-Fa-f]{6}$")) {
            s.setCertTextColorHex(req.certTextColorHex());
        }

        s = settingsRepository.save(s);
        return toSettingsDto(s);
    }

    public QuizSettingsDto toSettingsDto(QuizSettings s) {
        return new QuizSettingsDto(
                s.getCollegeName(), s.getEventTitle(), s.getEventSubtitle(), s.getEventDate(),
                s.getQuestionSet(), s.getDurationMinutes(), s.getPassingScoreExclusive(),
                s.isRegistrationEnabled(), s.isQuizOpen(), s.isAnswerKeyVisible(),
                s.getTemplateFilename(), s.getTemplateContentType(), s.getTemplateWidthPx(), s.getTemplateHeightPx(),
                s.getTemplateFilename() != null && !s.getTemplateFilename().isBlank(),
                s.getCertNameXPct(), s.getCertNameYPct(), s.getCertNameFontSize(),
                s.getCertRegXPct(), s.getCertRegYPct(), s.getCertRegFontSize(), s.isCertShowRegNo(),
                s.getCertDeptXPct(), s.getCertDeptYPct(), s.getCertDeptFontSize(), s.isCertShowDept(),
                s.getCertScoreXPct(), s.getCertScoreYPct(), s.getCertScoreFontSize(), s.isCertShowScore(),
                s.getCertEventXPct(), s.getCertEventYPct(), s.getCertEventFontSize(), s.isCertShowEvent(),
                s.getCertDateXPct(), s.getCertDateYPct(), s.getCertDateFontSize(), s.isCertShowDate(),
                s.getCertIdXPct(), s.getCertIdYPct(), s.getCertIdFontSize(), s.isCertShowId(),
                s.getCertTextColorHex()
        );
    }

    private AdminQuestionDto toAdminQuestionDto(Question q) {
        return new AdminQuestionDto(
                q.getId(),
                q.getQuestionNumber(),
                q.getQuestionSet(),
                q.getSectionTitle(),
                q.getQuestionText(),
                q.getMarks(),
                q.isActive(),
                q.getOptions().stream()
                        .sorted(Comparator.comparing(Option::getSortOrder))
                        .map(o -> new AdminOptionDto(o.getId(), o.getOptionKey(), o.getOptionText(), o.getSortOrder(), o.isCorrect()))
                        .toList()
        );
    }

    private QuizSettings getSettingsEntity() {
        return settingsRepository.findById(1).orElseGet(() -> {
            QuizSettings s = new QuizSettings();
            s.setId(1);
            return settingsRepository.save(s);
        });
    }

    private String blankToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }

    private String csv(String val) {
        if (val == null) return "";
        String escaped = val.replace("\"", "\"\"");
        // Mitigate CSV formula injection in Excel
        if (!escaped.isEmpty() && "=+-@".indexOf(escaped.charAt(0)) >= 0) {
            escaped = "'" + escaped;
        }
        return "\"" + escaped + "\"";
    }

    private double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private double clampFont(double v) {
        return Math.max(6.0, Math.min(72.0, v));
    }
}
