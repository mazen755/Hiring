package com.example.Hiring.Project.Entity.Interview;

import com.example.Hiring.Project.Entity.Application.Application;
import com.example.Hiring.Project.Common.Enums.InterviewOutcome;
import com.example.Hiring.Project.Common.Enums.InterviewStatus;
import com.example.Hiring.Project.Entity.Users.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "application_interviews")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplicationInterview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_interview_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interviewer_id")
    private User interviewer;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private InterviewStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private InterviewOutcome outcome;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(columnDefinition = "CLOB")
    private String feedback;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
