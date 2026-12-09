package com.example.Hiring.Project.Repository.ApplicationInterviewRepository;

import com.example.Hiring.Project.Entity.Interview.ApplicationInterview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationInterviewRepository extends JpaRepository<ApplicationInterview, Long> {

    List<ApplicationInterview> findAllByApplicationIdOrderByScheduledAtAscIdAsc(Long applicationId);

    Optional<ApplicationInterview> findByIdAndApplicationId(Long id, Long applicationId);
}
