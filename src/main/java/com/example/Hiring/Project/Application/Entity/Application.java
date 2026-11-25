package com.example.Hiring.Project.Application.Entity;

import com.example.Hiring.Project.HiringProcess.Entity.HiringProcess;
import com.example.Hiring.Project.Users.Entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.Map;

@Entity
@Table(name = "applications")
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

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "social_links", columnDefinition = "json")
    private Map<String, String> socialLinks;

    @Column(name = "cv_link", length = 500)
    private String cvLink;

    @Column(name = "history", columnDefinition = "TEXT")
    private String history;

    @Column(columnDefinition = "TEXT")
    private String skills;

    @Column(name = "referral", columnDefinition = "TEXT")
    private String refire;
}
