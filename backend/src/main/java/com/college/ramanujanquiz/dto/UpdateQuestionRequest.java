package com.college.ramanujanquiz.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record UpdateQuestionRequest(
        @NotNull(message = "Question number is required")
        @Min(1)
        Integer questionNumber,
        String sectionTitle,
        @NotBlank(message = "Question text is required")
        String questionText,
        @NotNull @Min(1)
        Integer marks,
        boolean active,
        @NotNull @Size(min = 4, max = 4, message = "Exactly 4 options (A-D) are required")
        @Valid
        List<OptionInput> options
) {
    public record OptionInput(
            @NotBlank String optionKey,
            @NotBlank String optionText,
            @NotNull Integer sortOrder,
            boolean correct
    ) {}
}
