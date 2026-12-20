package com.college.ramanujanquiz.dto;

import java.time.Instant;

public record AdminStudentRowDto(
        Long attemptId,
        String registerNumber,
        String fullName,
        String department,
        String yearOfStudy,
        String status,
        int correctAnswers,
        int wrongAnswers,
        int unansweredQuestions,
        int score,
        int totalQuestions,
        boolean qualified,
        String submissionReason,
        Instant startedAt,
        Instant submittedAt,
        Instant lastHeartbeatAt,
        String certificateCode
) {}
