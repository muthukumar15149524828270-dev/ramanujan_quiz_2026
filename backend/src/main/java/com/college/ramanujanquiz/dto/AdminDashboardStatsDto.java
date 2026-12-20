package com.college.ramanujanquiz.dto;

import java.util.List;

public record AdminDashboardStatsDto(
        long totalRegistrations,
        long currentlyActiveParticipants,
        long inProgressTotal,
        long completedQuizzes,
        long qualifiedStudents,
        long nonQualifiedStudents,
        double averageScore,
        int highestScore,
        int maxMarks,
        boolean registrationEnabled,
        boolean quizOpen,
        boolean answerKeyVisible,
        boolean certificateTemplateUploaded,
        List<String> departments,
        List<String> years
) {}
