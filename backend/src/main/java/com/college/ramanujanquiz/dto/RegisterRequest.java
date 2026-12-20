package com.college.ramanujanquiz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Student name is required")
        @Size(min = 2, max = 150, message = "Student name must be between 2 and 150 characters")
        String fullName,

        @NotBlank(message = "Register number is required")
        @Size(min = 3, max = 50, message = "Register number must be between 3 and 50 characters")
        String registerNumber,

        @NotBlank(message = "Year of study is required")
        @Size(max = 20, message = "Invalid year of study")
        String yearOfStudy,

        @NotBlank(message = "Department is required")
        @Size(min = 2, max = 100, message = "Department must be between 2 and 100 characters")
        String department
) {}
