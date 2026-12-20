package com.college.ramanujanquiz.dto;

import java.util.List;

public record AdminOptionDto(
        Long id,
        String optionKey,
        String optionText,
        Integer sortOrder,
        boolean correct
) {}
