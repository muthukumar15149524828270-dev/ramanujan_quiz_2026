package com.college.ramanujanquiz.dto;

import java.util.List;

public record AdminQuestionDto(
        Long id,
        Integer questionNumber,
        String questionSet,
        String sectionTitle,
        String questionText,
        Integer marks,
        boolean active,
        List<AdminOptionDto> options
) {}
