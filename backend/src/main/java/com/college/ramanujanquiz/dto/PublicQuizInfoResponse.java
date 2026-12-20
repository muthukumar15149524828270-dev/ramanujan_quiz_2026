package com.college.ramanujanquiz.dto;

public record PublicQuizInfoResponse(
        String collegeName,
        String eventTitle,
        String eventSubtitle,
        String eventDate,
        String questionSet,
        int totalQuestions,
        int maxMarks,
        int durationMinutes,
        int qualificationMinimumScore,
        boolean registrationEnabled,
        boolean quizOpen,
        boolean answerKeyVisible
) {}
