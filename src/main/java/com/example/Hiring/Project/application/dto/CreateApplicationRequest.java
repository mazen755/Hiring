package com.example.Hiring.Project.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record CreateApplicationRequest(
        @NotNull Long processId,
        @Size(max = 5000) String skills,
        @Size(max = 2000) String referral,
        @Size(max = 10) Map<String, String> socialLinks
) {
}
