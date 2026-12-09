package com.example.Hiring.Project.job.service;

import com.example.Hiring.Project.Common.Enums.EmploymentType;
import com.example.Hiring.Project.Common.Enums.HiringProcessStatus;
import com.example.Hiring.Project.Entity.HiringProcess.HiringProcess;
import com.example.Hiring.Project.Repository.HiringProcessRepository.HiringProcessRepository;
import com.example.Hiring.Project.Common.dto.PagedResponse;
import com.example.Hiring.Project.job.dto.JobResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobService {

    private final HiringProcessRepository hiringProcessRepository;

    public JobResponse getOpenJobDetails(Long processId) {
        HiringProcess process = hiringProcessRepository.findById(processId)
                .filter(opening -> opening.getStatus() == HiringProcessStatus.OPEN)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Open job not found"));
        return toResponse(process);
    }

    public PagedResponse<JobResponse> getOpenJobs(
            String q,
            String location,
            EmploymentType employmentType,
            int page,
            int size
    ) {
        String keyword = StringUtils.hasText(q) ? q.trim() : null;
        String locationFilter = StringUtils.hasText(location) ? location.trim() : null;

        Page<HiringProcess> result = hiringProcessRepository.findOpenJobs(
                HiringProcessStatus.OPEN,
                keyword,
                locationFilter,
                employmentType,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"))
        );

        Page<JobResponse> mapped = result.map(this::toResponse);
        return new PagedResponse<>(
                mapped.getContent(),
                mapped.getNumber(),
                mapped.getSize(),
                mapped.getTotalElements(),
                mapped.getTotalPages(),
                mapped.isFirst(),
                mapped.isLast()
        );
    }

    private JobResponse toResponse(HiringProcess process) {
        return new JobResponse(
                process.getId(),
                process.getJob().getId(),
                process.getJob().getTitle(),
                process.getJob().getDescription(),
                process.getJob().getEmploymentType(),
                process.getRequirements(),
                process.getLocation(),
                process.getCreatedAt()
        );
    }
}
