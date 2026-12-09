package com.example.Hiring.Project.Repository.ApplicationStageHistoryRepository;

import com.example.Hiring.Project.Entity.Application.ApplicationStageHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationStageHistoryRepository extends JpaRepository<ApplicationStageHistory, Long> {

    List<ApplicationStageHistory> findAllByApplicationIdOrderByIdAsc(Long applicationId);
}
