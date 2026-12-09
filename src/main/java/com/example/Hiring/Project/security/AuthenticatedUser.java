package com.example.Hiring.Project.security;

public record AuthenticatedUser(Long id, String email, String role) {
}
