package com.example.Hiring.Project.Repository.AssessmentStatusRepository;

import com.example.Hiring.Project.Entity.Assessment.AssessmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssessmentStatusRepository extends JpaRepository<AssessmentStatus, Long> {

    Optional<AssessmentStatus> findByStatusNameIgnoreCase(String statusName);
}
