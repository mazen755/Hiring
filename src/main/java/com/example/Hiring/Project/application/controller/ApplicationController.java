package com.example.Hiring.Project.application.controller;

import com.example.Hiring.Project.application.dto.ApplicationDetailResponse;
import com.example.Hiring.Project.application.dto.ApplicationSummaryResponse;
import com.example.Hiring.Project.application.dto.CompleteAssessmentRequest;
import com.example.Hiring.Project.application.dto.CreateApplicationRequest;
import com.example.Hiring.Project.application.dto.CvResponse;
import com.example.Hiring.Project.application.service.ApplicationService;
import com.example.Hiring.Project.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@Validated
@PreAuthorize("hasRole('EMPLOYEE')")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApplicationDetailResponse> createApplication(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CreateApplicationRequest request
    ) {
        return ResponseEntity.status(201).body(applicationService.createApplication(user.id(), request));
    }

    @GetMapping
    public ResponseEntity<List<ApplicationSummaryResponse>> getMyApplications(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(applicationService.getMyApplications(user.id()));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<ApplicationDetailResponse> getApplication(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long applicationId
    ) {
        return ResponseEntity.ok(applicationService.getApplication(user.id(), applicationId));
    }

    @PostMapping("/{applicationId}/cv")
    public ResponseEntity<CvResponse> uploadCv(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long applicationId,
            @RequestParam("cv") MultipartFile file
    ) {
        return ResponseEntity.ok(applicationService.uploadCv(user.id(), applicationId, file));
    }

    @GetMapping("/{applicationId}/cv")
    public ResponseEntity<Resource> downloadCv(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long applicationId
    ) {
        ApplicationService.CvDownload download = applicationService.downloadCv(user.id(), applicationId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("cv-" + applicationId + download.extension())
                .build());
        headers.setContentType(MediaType.parseMediaType(download.contentType()));
        headers.setCacheControl("no-store");
        return ResponseEntity.ok().headers(headers).body(download.resource());
    }

    @PostMapping("/{applicationId}/assessments/{assessmentId}/complete")
    public ResponseEntity<ApplicationDetailResponse> completeAssessment(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long applicationId,
            @PathVariable Long assessmentId,
            @Valid @RequestBody CompleteAssessmentRequest request
    ) {
        return ResponseEntity.ok(applicationService.completeAssessment(
                user.id(), applicationId, assessmentId, request));
    }

    @PostMapping("/{applicationId}/interviews/{interviewId}/attend")
    public ResponseEntity<ApplicationDetailResponse> attendInterview(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long applicationId,
            @PathVariable Long interviewId
    ) {
        return ResponseEntity.ok(applicationService.attendInterview(user.id(), applicationId, interviewId));
    }
}
