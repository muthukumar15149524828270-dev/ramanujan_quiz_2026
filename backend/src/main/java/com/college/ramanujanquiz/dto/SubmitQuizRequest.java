package com.college.ramanujanquiz.dto;

public record SubmitQuizRequest(
        String reason,
        String attemptToken
) {}
