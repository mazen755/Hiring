package com.example.Hiring.Project.job.controller;

import com.example.Hiring.Project.Common.Enums.EmploymentType;
import com.example.Hiring.Project.Common.dto.PagedResponse;
import com.example.Hiring.Project.job.dto.JobResponse;
import com.example.Hiring.Project.job.service.JobService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
@Validated
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping("/{processId}")
    public ResponseEntity<JobResponse> getOpenJobDetails(@PathVariable Long processId) {
        return ResponseEntity.ok(jobService.getOpenJobDetails(processId));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<JobResponse>> getOpenJobs(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) EmploymentType employmentType,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size
    ) {
        return ResponseEntity.ok(jobService.getOpenJobs(q, location, employmentType, page, size));
    }
}
