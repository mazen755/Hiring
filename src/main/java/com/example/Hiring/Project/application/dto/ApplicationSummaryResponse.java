package com.example.Hiring.Project.application.dto;

import com.example.Hiring.Project.Common.Enums.ApplicationStage;

import java.time.LocalDateTime;

public record ApplicationSummaryResponse(
        Long id,
        Long processId,
        Long jobId,
        String jobTitle,
        ApplicationStage currentStage,
        boolean cvUploaded,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
