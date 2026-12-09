package com.example.Hiring.Project.Repository.ApplicationRepository;

import com.example.Hiring.Project.Entity.Application.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByHiringProcessIdAndCandidateId(Long processId, Long candidateId);

    List<Application> findAllByCandidateIdOrderByCreatedAtDescIdDesc(Long candidateId);

    Optional<Application> findByIdAndCandidateId(Long id, Long candidateId);
}
