package com.example.Hiring.Project.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.cv")
public record CvProperties(
        @NotBlank String storageDir,
        @Positive long maxBytes
) {
}
