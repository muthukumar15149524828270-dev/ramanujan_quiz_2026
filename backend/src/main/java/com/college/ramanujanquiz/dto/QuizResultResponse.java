package com.college.ramanujanquiz.dto;

import java.time.Instant;

public record QuizResultResponse(
        Long attemptId,
        String attemptUid,
        String studentName,
        String registerNumber,
        String department,
        String yearOfStudy,
        int totalQuestions,
        int correctAnswers,
        int wrongAnswers,
        int unansweredQuestions,
        int score,
        int maxMarks,
        boolean qualified,
        String qualificationStatus,
        String submissionReason,
        Instant startedAt,
        Instant submittedAt,
        boolean certificateEligible,
        String certificateCode,
        boolean answerKeyVisible
) {}
