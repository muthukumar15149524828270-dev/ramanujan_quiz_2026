package com.college.ramanujanquiz.controller;

import com.college.ramanujanquiz.dto.*;
import com.college.ramanujanquiz.entity.SubmissionReason;
import com.college.ramanujanquiz.exception.ApiException;
import com.college.ramanujanquiz.security.JwtService;
import com.college.ramanujanquiz.security.StudentAttemptAuth;
import com.college.ramanujanquiz.service.StudentQuizService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/quiz")
public class StudentQuizController {
    private final StudentQuizService studentQuizService;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public StudentQuizController(StudentQuizService studentQuizService,
                                 JwtService jwtService,
                                 ObjectMapper objectMapper) {
        this.studentQuizService = studentQuizService;
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/register")
    public ResponseEntity<QuizSessionResponse> register(@Valid @RequestBody RegisterRequest req,
                                                        HttpServletRequest httpReq) {
        String ip = extractIp(httpReq);
        String ua = httpReq.getHeader("User-Agent");
        QuizSessionResponse session = studentQuizService.registerAndStart(req, ip, ua);
        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    @GetMapping("/session")
    public QuizSessionResponse getSession(Authentication auth) {
        return studentQuizService.getSession(requireStudent(auth));
    }

    @PostMapping("/answer")
    public SaveAnswerResponse saveAnswer(@Valid @RequestBody SaveAnswerRequest req,
                                         Authentication auth) {
        return studentQuizService.saveAnswer(requireStudent(auth), req);
    }

    /**
     * Supports BOTH standard JSON + Bearer header AND navigator.sendBeacon(url, Blob/string)
     * carrying attemptToken in body so tab-switch / pagehide auto-submission is reliable.
     */
    @PostMapping("/submit")
    public QuizResultResponse submit(@RequestBody(required = false) String rawBody,
                                     Authentication auth) {
        SubmitQuizRequest req = new SubmitQuizRequest("MANUAL", null);
        if (rawBody != null && !rawBody.isBlank()) {
            try {
                req = objectMapper.readValue(rawBody, SubmitQuizRequest.class);
            } catch (Exception ignored) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PAYLOAD", "Invalid submission payload.");
            }
        }

        StudentAttemptAuth studentAuth = null;
        if (auth != null && auth.getPrincipal() instanceof StudentAttemptAuth sa) {
            studentAuth = sa;
        } else if (req.attemptToken() != null && !req.attemptToken().isBlank()) {
            studentAuth = jwtService.extractStudentAttempt(req.attemptToken());
        }

        if (studentAuth == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Valid student attempt token is required.");
        }

        SubmissionReason reason = StudentQuizService.parseReason(req.reason());
        return studentQuizService.submitQuiz(studentAuth, reason);
    }

    @GetMapping("/result")
    public QuizResultResponse result(Authentication auth) {
        return studentQuizService.getResult(requireStudent(auth));
    }

    @PostMapping("/heartbeat")
    public Map<String, String> heartbeat(Authentication auth) {
        studentQuizService.heartbeat(requireStudent(auth));
        return Map.of("status", "ok");
    }

    private StudentAttemptAuth requireStudent(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof StudentAttemptAuth sa)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Student authentication required.");
        }
        return sa;
    }

    private String extractIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }
}
