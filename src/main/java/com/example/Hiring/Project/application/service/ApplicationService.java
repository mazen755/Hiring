package com.example.Hiring.Project.application.service;

import com.example.Hiring.Project.Common.Enums.ApplicationStage;
import com.example.Hiring.Project.Common.Enums.AssessmentOutcome;
import com.example.Hiring.Project.Common.Enums.HiringProcessStatus;
import com.example.Hiring.Project.Common.Enums.InterviewOutcome;
import com.example.Hiring.Project.Common.Enums.InterviewStatus;
import com.example.Hiring.Project.Entity.Application.Application;
import com.example.Hiring.Project.Entity.Application.ApplicationStageHistory;
import com.example.Hiring.Project.Entity.Assessment.ApplicationAssessment;
import com.example.Hiring.Project.Entity.Assessment.AssessmentStatus;
import com.example.Hiring.Project.Entity.HiringProcess.HiringProcess;
import com.example.Hiring.Project.Entity.Interview.ApplicationInterview;
import com.example.Hiring.Project.Entity.Users.User;
import com.example.Hiring.Project.Repository.ApplicationAssessmentRepository.ApplicationAssessmentRepository;
import com.example.Hiring.Project.Repository.ApplicationInterviewRepository.ApplicationInterviewRepository;
import com.example.Hiring.Project.Repository.ApplicationRepository.ApplicationRepository;
import com.example.Hiring.Project.Repository.ApplicationStageHistoryRepository.ApplicationStageHistoryRepository;
import com.example.Hiring.Project.Repository.AssessmentStatusRepository.AssessmentStatusRepository;
import com.example.Hiring.Project.Repository.HiringProcessRepository.HiringProcessRepository;
import com.example.Hiring.Project.Repository.UserRepository.UserRepository;
import com.example.Hiring.Project.application.dto.ApplicationDetailResponse;
import com.example.Hiring.Project.application.dto.ApplicationSummaryResponse;
import com.example.Hiring.Project.application.dto.CompleteAssessmentRequest;
import com.example.Hiring.Project.application.dto.CreateApplicationRequest;
import com.example.Hiring.Project.application.dto.CvResponse;
import com.example.Hiring.Project.application.storage.CvStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private static final Set<InterviewStatus> ATTENDABLE_STATUSES = Set.of(
            InterviewStatus.SCHEDULED,
            InterviewStatus.CONFIRMED,
            InterviewStatus.RESCHEDULED
    );

    private final ApplicationRepository applicationRepository;
    private final HiringProcessRepository hiringProcessRepository;
    private final UserRepository userRepository;
    private final ApplicationStageHistoryRepository stageHistoryRepository;
    private final ApplicationAssessmentRepository assessmentRepository;
    private final ApplicationInterviewRepository interviewRepository;
    private final AssessmentStatusRepository assessmentStatusRepository;
    private final CvStorageService cvStorageService;

    @Transactional
    public ApplicationDetailResponse createApplication(Long userId, CreateApplicationRequest request) {
        HiringProcess process = hiringProcessRepository.findById(request.processId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job opening not found"));
        if (process.getStatus() != HiringProcessStatus.OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Job is not open for applications");
        }
        if (applicationRepository.existsByHiringProcessIdAndCandidateId(process.getId(), userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already applied for this job");
        }

        User candidate = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required"));
        validateSocialLinks(request.socialLinks());

        Application application = Application.builder()
                .hiringProcess(process)
                .candidate(candidate)
                .currentStage(ApplicationStage.APPLIED)
                .socialLinks(request.socialLinks())
                .skills(request.skills())
                .refire(request.referral())
                .build();

        Application saved;
        try {
            saved = applicationRepository.saveAndFlush(application);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already applied for this job");
        }
        stageHistoryRepository.save(ApplicationStageHistory.builder()
                .application(saved)
                .newStage(ApplicationStage.APPLIED)
                .build());
        return toDetail(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationSummaryResponse> getMyApplications(Long userId) {
        return applicationRepository.findAllByCandidateIdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApplicationDetailResponse getApplication(Long userId, Long applicationId) {
        return toDetail(getOwnedApplication(userId, applicationId));
    }

    @Transactional
    public CvResponse uploadCv(Long userId, Long applicationId, MultipartFile file) {
        Application application = getOwnedApplication(userId, applicationId);
        if (application.getCvLink() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CV is already attached to this application");
        }

        CvStorageService.StoredCv stored = cvStorageService.store(file);
        application.setCvLink(stored.link());
        try {
            applicationRepository.saveAndFlush(application);
        } catch (RuntimeException ex) {
            cvStorageService.delete(stored.link());
            throw ex;
        }
        return new CvResponse(cvDownloadUrl(applicationId));
    }

    @Transactional(readOnly = true)
    public CvDownload downloadCv(Long userId, Long applicationId) {
        Application application = getOwnedApplication(userId, applicationId);
        if (application.getCvLink() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CV is not attached to this application");
        }
        CvStorageService.LoadedCv loaded = cvStorageService.load(application.getCvLink());
        String extension = application.getCvLink().substring(application.getCvLink().lastIndexOf('.'));
        return new CvDownload(loaded.resource(), loaded.contentType(), extension);
    }

    @Transactional
    public ApplicationDetailResponse completeAssessment(
            Long userId,
            Long applicationId,
            Long assessmentId,
            CompleteAssessmentRequest request
    ) {
        Application application = getOwnedApplication(userId, applicationId);
        requireStage(application, ApplicationStage.ASSESSMENT, "Assessment is not available at the current stage");

        ApplicationAssessment assessment = assessmentRepository.findByIdAndApplicationId(assessmentId, applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found"));
        if (assessment.getCompletedAt() != null
                || (assessment.getStatus() != null && "COMPLETED".equalsIgnoreCase(assessment.getStatus().getStatusName()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Assessment is already completed");
        }
        if (assessment.getScheduledAt() != null && assessment.getScheduledAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Assessment is not available yet");
        }

        AssessmentStatus completedStatus = assessmentStatusRepository.findByStatusNameIgnoreCase("COMPLETED")
                .orElseThrow(() -> new IllegalStateException("COMPLETED assessment status is not configured"));
        assessment.setStatus(completedStatus);
        assessment.setOutcome(AssessmentOutcome.PENDING);
        assessment.setSubmission(request.submission().trim());
        assessment.setCompletedAt(LocalDateTime.now());
        assessmentRepository.saveAndFlush(assessment);
        return toDetail(application);
    }

    @Transactional
    public ApplicationDetailResponse attendInterview(Long userId, Long applicationId, Long interviewId) {
        Application application = getOwnedApplication(userId, applicationId);
        requireStage(application, ApplicationStage.INTERVIEW, "Interview is not available at the current stage");

        ApplicationInterview interview = interviewRepository.findByIdAndApplicationId(interviewId, applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interview not found"));
        if (!ATTENDABLE_STATUSES.contains(interview.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Interview cannot be attended in its current status");
        }
        if (interview.getScheduledAt() == null || interview.getScheduledAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Interview has not started yet");
        }

        interview.setStatus(InterviewStatus.COMPLETED);
        interview.setOutcome(InterviewOutcome.PENDING);
        interview.setCompletedAt(LocalDateTime.now());
        interviewRepository.saveAndFlush(interview);
        return toDetail(application);
    }

    private Application getOwnedApplication(Long userId, Long applicationId) {
        return applicationRepository.findByIdAndCandidateId(applicationId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }

    private void requireStage(Application application, ApplicationStage required, String message) {
        if (application.getCurrentStage() != required) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }

    private void validateSocialLinks(Map<String, String> socialLinks) {
        if (socialLinks == null) {
            return;
        }
        for (Map.Entry<String, String> entry : socialLinks.entrySet()) {
            if (entry.getKey() == null || entry.getKey().isBlank() || entry.getKey().length() > 100
                    || entry.getValue() == null || entry.getValue().length() > 500) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid social link entry");
            }
        }
    }

    private ApplicationSummaryResponse toSummary(Application application) {
        HiringProcess process = application.getHiringProcess();
        return new ApplicationSummaryResponse(
                application.getId(),
                process.getId(),
                process.getJob().getId(),
                process.getJob().getTitle(),
                application.getCurrentStage(),
                application.getCvLink() != null,
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }

    private ApplicationDetailResponse toDetail(Application application) {
        HiringProcess process = application.getHiringProcess();
        List<ApplicationDetailResponse.AssessmentView> assessments = assessmentRepository
                .findAllByApplicationIdOrderByScheduledAtAscIdAsc(application.getId()).stream()
                .map(this::toAssessmentView)
                .toList();
        List<ApplicationDetailResponse.InterviewView> interviews = interviewRepository
                .findAllByApplicationIdOrderByScheduledAtAscIdAsc(application.getId()).stream()
                .map(this::toInterviewView)
                .toList();
        List<ApplicationDetailResponse.HistoryView> history = stageHistoryRepository
                .findAllByApplicationIdOrderByIdAsc(application.getId()).stream()
                .map(entry -> new ApplicationDetailResponse.HistoryView(
                        entry.getId(), entry.getPreviousStage(), entry.getNewStage(), entry.getChangedAt()))
                .toList();

        return new ApplicationDetailResponse(
                application.getId(),
                process.getId(),
                process.getJob().getId(),
                process.getJob().getTitle(),
                process.getJob().getDescription(),
                process.getJob().getEmploymentType(),
                process.getLocation(),
                application.getCurrentStage(),
                application.getCvLink() == null ? null : cvDownloadUrl(application.getId()),
                application.getSkills(),
                application.getRefire(),
                application.getSocialLinks(),
                application.getCreatedAt(),
                application.getUpdatedAt(),
                assessments,
                interviews,
                history
        );
    }

    private ApplicationDetailResponse.AssessmentView toAssessmentView(ApplicationAssessment assessment) {
        return new ApplicationDetailResponse.AssessmentView(
                assessment.getId(),
                assessment.getAssessmentType().getName(),
                assessment.getStatus() == null ? null : assessment.getStatus().getStatusName(),
                assessment.getOutcome(),
                assessment.getScore(),
                assessment.getInstructions(),
                assessment.getSubmission(),
                assessment.getScheduledAt(),
                assessment.getCompletedAt()
        );
    }

    private ApplicationDetailResponse.InterviewView toInterviewView(ApplicationInterview interview) {
        return new ApplicationDetailResponse.InterviewView(
                interview.getId(),
                interview.getInterviewer() == null ? null : interview.getInterviewer().getFullName(),
                interview.getStatus(),
                interview.getOutcome(),
                interview.getScheduledAt(),
                interview.getFeedback(),
                interview.getCompletedAt()
        );
    }

    private String cvDownloadUrl(Long applicationId) {
        return "/api/applications/" + applicationId + "/cv";
    }

    public record CvDownload(Resource resource, String contentType, String extension) {
    }
}
