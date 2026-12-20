package com.college.ramanujanquiz.dto;

import java.time.Instant;

public record SaveAnswerResponse(
        Long questionId,
        String selectedOptionKey,
        Instant savedAt,
        Instant serverNow
) {}
