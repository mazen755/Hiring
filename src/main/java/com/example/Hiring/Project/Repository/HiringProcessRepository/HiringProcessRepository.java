package com.example.Hiring.Project.Repository.HiringProcessRepository;

import com.example.Hiring.Project.Common.Enums.EmploymentType;
import com.example.Hiring.Project.Common.Enums.HiringProcessStatus;
import com.example.Hiring.Project.Entity.HiringProcess.HiringProcess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HiringProcessRepository extends JpaRepository<HiringProcess, Long> {

    @Query(value = """
            select h from HiringProcess h
            join fetch h.job j
            where h.status = :status
              and (:q is null
                   or locate(lower(:q), lower(j.title)) > 0
                   or locate(lower(:q), lower(j.description)) > 0
                   or locate(lower(:q), lower(h.requirements)) > 0)
              and (:location is null
                   or locate(lower(:location), lower(h.location)) > 0)
              and (:employmentType is null or j.employmentType = :employmentType)
            """, countQuery = """
            select count(h) from HiringProcess h
            join h.job j
            where h.status = :status
              and (:q is null
                   or locate(lower(:q), lower(j.title)) > 0
                   or locate(lower(:q), lower(j.description)) > 0
                   or locate(lower(:q), lower(h.requirements)) > 0)
              and (:location is null
                   or locate(lower(:location), lower(h.location)) > 0)
              and (:employmentType is null or j.employmentType = :employmentType)
            """)
    Page<HiringProcess> findOpenJobs(
            @Param("status") HiringProcessStatus status,
            @Param("q") String q,
            @Param("location") String location,
            @Param("employmentType") EmploymentType employmentType,
            Pageable pageable
    );
}
