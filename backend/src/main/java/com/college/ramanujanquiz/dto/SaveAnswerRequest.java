package com.college.ramanujanquiz.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record SaveAnswerRequest(
        @NotNull(message = "Question ID is required")
        Long questionId,

        @Pattern(regexp = "^[ABCD]$", message = "Option key must be A, B, C, or D")
        String selectedOptionKey
) {}
