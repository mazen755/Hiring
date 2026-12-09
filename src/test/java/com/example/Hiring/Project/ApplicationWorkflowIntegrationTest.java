package com.example.Hiring.Project;

import com.example.Hiring.Project.Common.Enums.ApplicationStage;
import com.example.Hiring.Project.Common.Enums.AssessmentOutcome;
import com.example.Hiring.Project.Common.Enums.EmploymentType;
import com.example.Hiring.Project.Common.Enums.HiringProcessStatus;
import com.example.Hiring.Project.Common.Enums.InterviewOutcome;
import com.example.Hiring.Project.Common.Enums.InterviewStatus;
import com.example.Hiring.Project.Common.Enums.RoleName;
import com.example.Hiring.Project.Common.Enums.UserCreationSource;
import com.example.Hiring.Project.Entity.Application.Application;
import com.example.Hiring.Project.Entity.Assessment.ApplicationAssessment;
import com.example.Hiring.Project.Entity.Assessment.AssessmentStatus;
import com.example.Hiring.Project.Entity.Assessment.AssessmentType;
import com.example.Hiring.Project.Entity.HiringProcess.HiringProcess;
import com.example.Hiring.Project.Entity.Interview.ApplicationInterview;
import com.example.Hiring.Project.Entity.Job.Job;
import com.example.Hiring.Project.Entity.Users.Role;
import com.example.Hiring.Project.Entity.Users.User;
import com.example.Hiring.Project.Repository.ApplicationAssessmentRepository.ApplicationAssessmentRepository;
import com.example.Hiring.Project.Repository.ApplicationInterviewRepository.ApplicationInterviewRepository;
import com.example.Hiring.Project.Repository.ApplicationRepository.ApplicationRepository;
import com.example.Hiring.Project.Repository.AssessmentStatusRepository.AssessmentStatusRepository;
import com.example.Hiring.Project.Repository.AssessmentTypeRepository.AssessmentTypeRepository;
import com.example.Hiring.Project.Repository.HiringProcessRepository.HiringProcessRepository;
import com.example.Hiring.Project.Repository.JobRepository.JobRepository;
import com.example.Hiring.Project.Repository.RoleRepository.RoleRepository;
import com.example.Hiring.Project.Repository.UserRepository.UserRepository;
import com.example.Hiring.Project.security.JwtService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApplicationWorkflowIntegrationTest {

    private static final byte[] PDF_CONTENT = "%PDF-1.4 test cv".getBytes(StandardCharsets.US_ASCII);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private HiringProcessRepository hiringProcessRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ApplicationAssessmentRepository assessmentRepository;

    @Autowired
    private ApplicationInterviewRepository interviewRepository;

    @Autowired
    private AssessmentTypeRepository assessmentTypeRepository;

    @Autowired
    private AssessmentStatusRepository assessmentStatusRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void jobDetailsAreAvailableOnlyForOpenJobs() throws Exception {
        String token = registerAndLogin("details@example.com");
        Long openProcessId = createOpening("Backend Developer", HiringProcessStatus.OPEN);
        Long closedProcessId = createOpening("Closed Developer", HiringProcessStatus.CLOSED);

        mockMvc.perform(get("/api/jobs/{id}", openProcessId))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/jobs/{id}", openProcessId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processId").value(openProcessId))
                .andExpect(jsonPath("$.title").value("Backend Developer"))
                .andExpect(jsonPath("$.description").value("Build APIs"))
                .andExpect(jsonPath("$.requirements").value("Java and Spring"))
                .andExpect(jsonPath("$.employmentType").value("FULL_TIME"));

        mockMvc.perform(get("/api/jobs/{id}", closedProcessId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void employeeCanApplyOnceOnlyToAnOpenJob() throws Exception {
        String token = registerAndLogin("apply@example.com");
        Long openProcessId = createOpening("Backend Developer", HiringProcessStatus.OPEN);
        Long closedProcessId = createOpening("Closed Developer", HiringProcessStatus.CLOSED);
        String request = """
                {
                  "processId": %d,
                  "skills": "Java, Spring Boot",
                  "referral": "Company website",
                  "socialLinks": {"linkedin": "https://linkedin.com/in/example"}
                }
                """.formatted(openProcessId);

        MvcResult result = mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.currentStage").value("APPLIED"))
                .andExpect(jsonPath("$.jobTitle").value("Backend Developer"))
                .andExpect(jsonPath("$.cvDownloadUrl").isEmpty())
                .andExpect(jsonPath("$.history[0].newStage").value("APPLIED"))
                .andReturn();
        Long applicationId = ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("You have already applied for this job"));

        mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"processId": %d}
                                """.formatted(closedProcessId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Job is not open for applications"));

        assertThat(applicationRepository.existsByHiringProcessIdAndCandidateId(openProcessId,
                userRepository.findByEmailIgnoreCase("apply@example.com").orElseThrow().getId())).isTrue();
        assertThat(applicationId).isNotNull();
    }

    @Test
    void cvUploadValidatesTheFileAndIsPrivateToItsOwner() throws Exception {
        String ownerToken = registerAndLogin("cv-owner@example.com");
        String otherToken = registerAndLogin("cv-other@example.com");
        Long applicationId = apply(ownerToken, createOpening("Backend Developer", HiringProcessStatus.OPEN));

        mockMvc.perform(multipart("/api/applications/{id}/cv", applicationId)
                        .file(new MockMultipartFile("cv", "cv.exe", "application/x-msdownload", "not-a-cv".getBytes()))
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isBadRequest());

        mockMvc.perform(multipart("/api/applications/{id}/cv", applicationId)
                        .file(new MockMultipartFile("cv", "cv.pdf", MediaType.APPLICATION_PDF_VALUE, "not-a-pdf".getBytes()))
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("CV content does not match its file type"));

        mockMvc.perform(multipart("/api/applications/{id}/cv", applicationId)
                        .file(new MockMultipartFile("cv", "resume.pdf", MediaType.APPLICATION_PDF_VALUE, PDF_CONTENT))
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.downloadUrl").value("/api/applications/" + applicationId + "/cv"));

        mockMvc.perform(multipart("/api/applications/{id}/cv", applicationId)
                        .file(new MockMultipartFile("cv", "resume.pdf", MediaType.APPLICATION_PDF_VALUE, PDF_CONTENT))
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/applications/{id}/cv", applicationId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(PDF_CONTENT));

        mockMvc.perform(get("/api/applications/{id}/cv", applicationId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/applications/{id}/cv", applicationId))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/applications/{id}", applicationId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cvDownloadUrl").value("/api/applications/" + applicationId + "/cv"));
    }

    @Test
    void employeeTracksOnlyTheirOwnApplications() throws Exception {
        String ownerToken = registerAndLogin("track-owner@example.com");
        String otherToken = registerAndLogin("track-other@example.com");
        Long applicationId = apply(ownerToken, createOpening("Backend Developer", HiringProcessStatus.OPEN));

        mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(applicationId))
                .andExpect(jsonPath("$[0].currentStage").value("APPLIED"))
                .andExpect(jsonPath("$[0].cvUploaded").value(false));

        mockMvc.perform(get("/api/applications/{id}", applicationId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStage").value("APPLIED"))
                .andExpect(jsonPath("$.history.length()").value(1))
                .andExpect(jsonPath("$.history[0].newStage").value("APPLIED"));

        mockMvc.perform(get("/api/applications/{id}", applicationId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void employeeCompletesAnAvailableAssessment() throws Exception {
        String token = registerAndLogin("assessment@example.com");
        String otherToken = registerAndLogin("assessment-other@example.com");
        Long applicationId = apply(token, createOpening("Backend Developer", HiringProcessStatus.OPEN));
        setStage(applicationId, ApplicationStage.ASSESSMENT);
        ApplicationAssessment assessment = createAssessment(applicationId, LocalDateTime.now().minusHours(1));

        mockMvc.perform(post("/api/applications/{id}/assessments/{assessmentId}/complete", applicationId, assessment.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"submission": "Completed technical assessment answers"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStage").value("ASSESSMENT"))
                .andExpect(jsonPath("$.assessments[0].status").value("COMPLETED"))
                .andExpect(jsonPath("$.assessments[0].outcome").value("PENDING"))
                .andExpect(jsonPath("$.assessments[0].completedAt").isNotEmpty())
                .andExpect(jsonPath("$.assessments[0].submission").value("Completed technical assessment answers"));

        mockMvc.perform(post("/api/applications/{id}/assessments/{assessmentId}/complete", applicationId, assessment.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"submission": "Duplicate submission"}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/applications/{id}/assessments/{assessmentId}/complete", applicationId, assessment.getId())
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"submission": "Other user submission"}
                                """))
                .andExpect(status().isNotFound());

        Long futureApplicationId = apply(token, createOpening("Frontend Developer", HiringProcessStatus.OPEN));
        setStage(futureApplicationId, ApplicationStage.ASSESSMENT);
        ApplicationAssessment futureAssessment = createAssessment(futureApplicationId, LocalDateTime.now().plusHours(1));
        mockMvc.perform(post("/api/applications/{id}/assessments/{assessmentId}/complete", futureApplicationId, futureAssessment.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"submission": "Too early"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Assessment is not available yet"));
    }

    @Test
    void employeeAttendsAStartedInterview() throws Exception {
        String token = registerAndLogin("interview@example.com");
        String otherToken = registerAndLogin("interview-other@example.com");
        Long applicationId = apply(token, createOpening("Backend Developer", HiringProcessStatus.OPEN));
        setStage(applicationId, ApplicationStage.INTERVIEW);
        ApplicationInterview interview = createInterview(applicationId, LocalDateTime.now().minusMinutes(30), InterviewStatus.SCHEDULED);

        mockMvc.perform(post("/api/applications/{id}/interviews/{interviewId}/attend", applicationId, interview.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStage").value("INTERVIEW"))
                .andExpect(jsonPath("$.interviews[0].status").value("COMPLETED"))
                .andExpect(jsonPath("$.interviews[0].outcome").value("PENDING"))
                .andExpect(jsonPath("$.interviews[0].completedAt").isNotEmpty());

        mockMvc.perform(post("/api/applications/{id}/interviews/{interviewId}/attend", applicationId, interview.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/applications/{id}/interviews/{interviewId}/attend", applicationId, interview.getId())
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());

        Long futureApplicationId = apply(token, createOpening("Frontend Developer", HiringProcessStatus.OPEN));
        setStage(futureApplicationId, ApplicationStage.INTERVIEW);
        ApplicationInterview futureInterview = createInterview(futureApplicationId, LocalDateTime.now().plusHours(1), InterviewStatus.CONFIRMED);
        mockMvc.perform(post("/api/applications/{id}/interviews/{interviewId}/attend", futureApplicationId, futureInterview.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Interview has not started yet"));
    }

    @Test
    void assessmentAndInterviewActionsRequireTheMatchingStage() throws Exception {
        String token = registerAndLogin("stages@example.com");
        Long applicationId = apply(token, createOpening("Backend Developer", HiringProcessStatus.OPEN));
        ApplicationAssessment assessment = createAssessment(applicationId, LocalDateTime.now().minusHours(1));
        ApplicationInterview interview = createInterview(applicationId, LocalDateTime.now().minusHours(1), InterviewStatus.SCHEDULED);

        mockMvc.perform(post("/api/applications/{id}/assessments/{assessmentId}/complete", applicationId, assessment.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"submission": "Wrong stage"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Assessment is not available at the current stage"));

        mockMvc.perform(post("/api/applications/{id}/interviews/{interviewId}/attend", applicationId, interview.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Interview is not available at the current stage"));
    }

    @Test
    void nonEmployeesCannotUseApplicationEndpoints() throws Exception {
        Role adminRole = roleRepository.findByRoleNameIgnoreCase(RoleName.ADMIN.name()).orElseThrow();
        User admin = userRepository.save(User.builder()
                .role(adminRole)
                .fullName("Admin User")
                .email("admin@example.com")
                .passwordHash("not-used")
                .createdVia(UserCreationSource.ADMIN_CREATED)
                .active(true)
                .build());
        String token = jwtService.generateToken(admin);

        mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    private String registerAndLogin(String email) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Test Employee",
                                  "email": "%s",
                                  "password": "StrongPass123"
                                }
                                """.formatted(email)))
                .andExpect(status().isCreated());

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "StrongPass123"
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    private Long createOpening(String title, HiringProcessStatus status) {
        Job job = jobRepository.save(Job.builder()
                .title(title)
                .description("Build APIs")
                .employmentType(EmploymentType.FULL_TIME)
                .build());
        return hiringProcessRepository.save(HiringProcess.builder()
                .job(job)
                .requirements("Java and Spring")
                .location("Cairo")
                .status(status)
                .build()).getId();
    }

    private Long apply(String token, Long processId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"processId": %d}
                                """.formatted(processId)))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private void setStage(Long applicationId, ApplicationStage stage) {
        Application application = applicationRepository.findById(applicationId).orElseThrow();
        application.setCurrentStage(stage);
        applicationRepository.saveAndFlush(application);
    }

    private ApplicationAssessment createAssessment(Long applicationId, LocalDateTime scheduledAt) {
        Application application = applicationRepository.findById(applicationId).orElseThrow();
        AssessmentType type = assessmentTypeRepository.save(AssessmentType.builder()
                .name("Technical Assessment " + UUID.randomUUID())
                .description("Technical skills assessment")
                .build());
        AssessmentStatus pending = assessmentStatusRepository.findByStatusNameIgnoreCase("PENDING").orElseThrow();
        return assessmentRepository.save(ApplicationAssessment.builder()
                .application(application)
                .assessmentType(type)
                .candidate(application.getCandidate())
                .status(pending)
                .outcome(AssessmentOutcome.PENDING)
                .instructions("Complete the assessment")
                .scheduledAt(scheduledAt)
                .build());
    }

    private ApplicationInterview createInterview(Long applicationId, LocalDateTime scheduledAt, InterviewStatus status) {
        Application application = applicationRepository.findById(applicationId).orElseThrow();
        return interviewRepository.save(ApplicationInterview.builder()
                .application(application)
                .status(status)
                .outcome(InterviewOutcome.PENDING)
                .scheduledAt(scheduledAt)
                .build());
    }
}
