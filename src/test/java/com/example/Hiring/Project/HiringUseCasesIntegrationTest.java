package com.example.Hiring.Project;

import com.example.Hiring.Project.Common.Enums.EmploymentType;
import com.example.Hiring.Project.Common.Enums.HiringProcessStatus;
import com.example.Hiring.Project.Common.Enums.UserCreationSource;
import com.example.Hiring.Project.Entity.HiringProcess.HiringProcess;
import com.example.Hiring.Project.Entity.Job.Job;
import com.example.Hiring.Project.Entity.Users.User;
import com.example.Hiring.Project.Repository.HiringProcessRepository.HiringProcessRepository;
import com.example.Hiring.Project.Repository.JobRepository.JobRepository;
import com.example.Hiring.Project.Repository.UserRepository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HiringUseCasesIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private HiringProcessRepository hiringProcessRepository;

    @Test
    void registerCreatesEmployeeEvenWhenClientSuppliesAdminRole() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Mona Ahmed",
                                  "email": "Mona.Ahmed@Example.com",
                                  "password": "StrongPass123",
                                  "phone": "01000000000",
                                  "role": "ADMIN"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("mona.ahmed@example.com"))
                .andExpect(jsonPath("$.user.role").value("EMPLOYEE"));

        User user = userRepository.findByEmailIgnoreCase("mona.ahmed@example.com").orElseThrow();
        assertThat(user.getCreatedVia()).isEqualTo(UserCreationSource.SELF_REGISTERED);
        assertThat(user.getPasswordHash()).isNotEqualTo("StrongPass123");
        assertThat(user.getActive()).isTrue();
    }

    @Test
    void registerRejectsDuplicateEmailAndInvalidInput() throws Exception {
        String request = """
                {
                  "fullName": "Mona Ahmed",
                  "email": "mona@example.com",
                  "password": "StrongPass123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request.replace("mona@example.com", "MONA@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email is already registered"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "",
                                  "email": "not-an-email",
                                  "password": "short"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.email").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.password").isNotEmpty());
    }

    @Test
    void loginReturnsTokenAndRejectsInvalidPassword() throws Exception {
        registerEmployee("login@example.com");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "LOGIN@example.com",
                                  "password": "StrongPass123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("login@example.com"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "login@example.com",
                                  "password": "WrongPassword123"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void jobEndpointsRequireValidAuthentication() throws Exception {
        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/jobs")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void browseJobsReturnsOnlyOpenHiringProcesses() throws Exception {
        String token = registerAndLogin("browse@example.com");
        createOpening("Backend Developer", "Build APIs", "Java", EmploymentType.FULL_TIME, "Cairo", HiringProcessStatus.OPEN);
        createOpening("Frontend Developer", "Build UIs", "React", EmploymentType.PART_TIME, "Alexandria", HiringProcessStatus.OPEN);
        createOpening("Closed Engineer", "Not available", "Java", EmploymentType.FULL_TIME, "Cairo", HiringProcessStatus.CLOSED);

        mockMvc.perform(get("/api/jobs")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].title")
                        .value(containsInAnyOrder("Backend Developer", "Frontend Developer")));
    }

    @Test
    void searchAndFilterJobsByKeywordLocationEmploymentTypeAndPage() throws Exception {
        String token = registerAndLogin("search@example.com");
        createOpening("Backend Developer", "Build APIs", "Java", EmploymentType.FULL_TIME, "Cairo", HiringProcessStatus.OPEN);
        createOpening("Frontend Developer", "Build UIs", "React", EmploymentType.PART_TIME, "Alexandria", HiringProcessStatus.OPEN);
        createOpening("Senior Backend Developer", "Build services", "Spring", EmploymentType.FULL_TIME, "Cairo", HiringProcessStatus.OPEN);

        mockMvc.perform(get("/api/jobs")
                        .header("Authorization", "Bearer " + token)
                        .param("q", "backend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/api/jobs")
                        .header("Authorization", "Bearer " + token)
                        .param("location", "alex"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Frontend Developer"));

        mockMvc.perform(get("/api/jobs")
                        .header("Authorization", "Bearer " + token)
                        .param("employmentType", "PART_TIME")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].employmentType").value("PART_TIME"));
    }

    @Test
    void jobFiltersRejectInvalidValues() throws Exception {
        String token = registerAndLogin("validation@example.com");

        mockMvc.perform(get("/api/jobs")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/jobs")
                        .header("Authorization", "Bearer " + token)
                        .param("employmentType", "UNKNOWN"))
                .andExpect(status().isBadRequest());
    }

    private void registerEmployee(String email) throws Exception {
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
    }

    private String registerAndLogin(String email) throws Exception {
        registerEmployee(email);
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

    private void createOpening(
            String title,
            String description,
            String requirements,
            EmploymentType employmentType,
            String location,
            HiringProcessStatus status
    ) {
        Job job = jobRepository.save(Job.builder()
                .title(title)
                .description(description)
                .employmentType(employmentType)
                .build());
        hiringProcessRepository.save(HiringProcess.builder()
                .job(job)
                .requirements(requirements)
                .location(location)
                .status(status)
                .build());
    }
}
