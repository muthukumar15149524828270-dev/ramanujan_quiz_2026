package com.college.ramanujanquiz.dto;

import java.util.List;

public record QuestionPublicDto(
        Long id,
        Integer questionNumber,
        String sectionTitle,
        String questionText,
        Integer marks,
        List<OptionPublicDto> options
) {}
