package com.example.Hiring.Project.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInSeconds,
        UserSummary user
) {
    public record UserSummary(
            Long id,
            String fullName,
            String email,
            String role
    ) {
    }
}
