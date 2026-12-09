package com.example.Hiring.Project.job.dto;

import com.example.Hiring.Project.Common.Enums.EmploymentType;

import java.time.LocalDateTime;

public record JobResponse(
        Long processId,
        Long jobId,
        String title,
        String description,
        EmploymentType employmentType,
        String requirements,
        String location,
        LocalDateTime createdAt
) {
}
