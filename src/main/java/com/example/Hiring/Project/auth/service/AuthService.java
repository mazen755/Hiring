package com.example.Hiring.Project.auth.service;

import com.example.Hiring.Project.Common.Enums.RoleName;
import com.example.Hiring.Project.Common.Enums.UserCreationSource;
import com.example.Hiring.Project.Entity.Users.Role;
import com.example.Hiring.Project.Entity.Users.User;
import com.example.Hiring.Project.Repository.RoleRepository.RoleRepository;
import com.example.Hiring.Project.Repository.UserRepository.UserRepository;
import com.example.Hiring.Project.auth.dto.AuthResponse;
import com.example.Hiring.Project.auth.dto.LoginRequest;
import com.example.Hiring.Project.auth.dto.RegisterRequest;
import com.example.Hiring.Project.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        Role employeeRole = roleRepository.findByRoleNameIgnoreCase(RoleName.EMPLOYEE.name())
                .orElseThrow(() -> new IllegalStateException("EMPLOYEE role is not configured"));

        User user = User.builder()
                .role(employeeRole)
                .fullName(request.fullName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .createdVia(UserCreationSource.SELF_REGISTERED)
                .active(true)
                .build();

        return buildAuthResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> invalidCredentials());

        if (!Boolean.TRUE.equals(user.getActive())
                || user.getRole() == null
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String role = user.getRole().getRoleName();
        return new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.expirationSeconds(),
                new AuthResponse.UserSummary(user.getId(), user.getFullName(), user.getEmail(), role)
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }
}
