package com.college.ramanujanquiz.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record QuizSessionResponse(
        Long attemptId,
        String attemptUid,
        String attemptToken,
        String studentName,
        String registerNumber,
        String yearOfStudy,
        String department,
        String status,
        Instant startedAt,
        Instant expiresAt,
        Instant serverNow,
        int totalQuestions,
        int durationMinutes,
        List<QuestionPublicDto> questions,
        Map<Long, String> savedAnswers
) {}
