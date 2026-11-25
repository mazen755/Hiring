package com.example.Hiring.Project.HiringProcess.Entity;

import com.example.Hiring.Project.Common.Enums.HiringProcessStatus;
import com.example.Hiring.Project.Job.Entity.Job;
import com.example.Hiring.Project.Users.Entity.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "hiring_process")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HiringProcess {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "process_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "requirements")
    private String requirements;

    @Column(length = 150)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private HiringProcessStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modified_by")
    private User modifiedBy;
}
