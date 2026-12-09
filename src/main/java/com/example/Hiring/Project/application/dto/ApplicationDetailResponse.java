package com.example.Hiring.Project.application.dto;

import com.example.Hiring.Project.Common.Enums.ApplicationStage;
import com.example.Hiring.Project.Common.Enums.AssessmentOutcome;
import com.example.Hiring.Project.Common.Enums.EmploymentType;
import com.example.Hiring.Project.Common.Enums.InterviewOutcome;
import com.example.Hiring.Project.Common.Enums.InterviewStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ApplicationDetailResponse(
        Long id,
        Long processId,
        Long jobId,
        String jobTitle,
        String jobDescription,
        EmploymentType employmentType,
        String location,
        ApplicationStage currentStage,
        String cvDownloadUrl,
        String skills,
        String referral,
        Map<String, String> socialLinks,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<AssessmentView> assessments,
        List<InterviewView> interviews,
        List<HistoryView> history
) {
    public record AssessmentView(
            Long id,
            String typeName,
            String status,
            AssessmentOutcome outcome,
            BigDecimal score,
            String instructions,
            String submission,
            LocalDateTime scheduledAt,
            LocalDateTime completedAt
    ) {
    }

    public record InterviewView(
            Long id,
            String interviewerName,
            InterviewStatus status,
            InterviewOutcome outcome,
            LocalDateTime scheduledAt,
            String feedback,
            LocalDateTime completedAt
    ) {
    }

    public record HistoryView(
            Long id,
            ApplicationStage previousStage,
            ApplicationStage newStage,
            LocalDateTime changedAt
    ) {
    }
}
