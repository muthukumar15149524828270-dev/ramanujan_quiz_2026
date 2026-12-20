package com.college.ramanujanquiz.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record OptionPublicDto(
        Long id,
        String optionKey,
        String optionText,
        Integer sortOrder
) {}
