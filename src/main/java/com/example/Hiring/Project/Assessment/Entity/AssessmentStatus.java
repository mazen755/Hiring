package com.example.Hiring.Project.Assessment.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "assesment_status")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AssessmentStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "status_id")
    private Long id;

    @Column(name = "status_name", nullable = false, unique = true, length = 50)
    private String statusName;
}
