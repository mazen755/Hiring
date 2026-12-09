package com.example.Hiring.Project.Repository.JobRepository;

import com.example.Hiring.Project.Entity.Job.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
}
