package com.college.ramanujanquiz.security;

public record StudentAttemptAuth(
        Long attemptId,
        Long studentId,
        String registerNumber
) {}
