package com.example.Hiring.Project.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompleteAssessmentRequest(
        @NotBlank @Size(max = 10000) String submission
) {
}
