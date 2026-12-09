package com.example.Hiring.Project.Repository.ApplicationAssessmentRepository;

import com.example.Hiring.Project.Entity.Assessment.ApplicationAssessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationAssessmentRepository extends JpaRepository<ApplicationAssessment, Long> {

    List<ApplicationAssessment> findAllByApplicationIdOrderByScheduledAtAscIdAsc(Long applicationId);

    Optional<ApplicationAssessment> findByIdAndApplicationId(Long id, Long applicationId);
}
