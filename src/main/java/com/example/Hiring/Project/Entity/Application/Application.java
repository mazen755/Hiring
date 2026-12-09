package com.example.Hiring.Project.Entity.Application;

import com.example.Hiring.Project.Common.Enums.ApplicationStage;
import com.example.Hiring.Project.Entity.HiringProcess.HiringProcess;
import com.example.Hiring.Project.Entity.Users.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "applications", uniqueConstraints = @UniqueConstraint(
        name = "uk_applications_process_candidate",
        columnNames = {"process_id", "user_id"}
))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "process_id", nullable = false)
    private HiringProcess hiringProcess;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User candidate;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_stage", nullable = false, length = 30)
    private ApplicationStage currentStage;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "social_links", columnDefinition = "json")
    private Map<String, String> socialLinks;

    @Column(name = "cv_link", length = 500)
    private String cvLink;

    @Column(name = "history", columnDefinition = "CLOB")
    private String history;

    @Column(columnDefinition = "CLOB")
    private String skills;

    @Column(name = "referral", columnDefinition = "CLOB")
    private String refire;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (currentStage == null) {
            currentStage = ApplicationStage.APPLIED;
        }
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
