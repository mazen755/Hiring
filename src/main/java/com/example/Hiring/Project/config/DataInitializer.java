package com.example.Hiring.Project.config;

import com.example.Hiring.Project.Common.Enums.RoleName;
import com.example.Hiring.Project.Entity.Assessment.AssessmentStatus;
import com.example.Hiring.Project.Entity.Users.Role;
import com.example.Hiring.Project.Repository.AssessmentStatusRepository.AssessmentStatusRepository;
import com.example.Hiring.Project.Repository.RoleRepository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final AssessmentStatusRepository assessmentStatusRepository;

    @Override
    public void run(ApplicationArguments args) {
        for (RoleName roleName : RoleName.values()) {
            roleRepository.findByRoleNameIgnoreCase(roleName.name())
                    .orElseGet(() -> roleRepository.save(Role.builder()
                            .roleName(roleName.name())
                            .build()));
        }

        for (String statusName : List.of("PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED")) {
            assessmentStatusRepository.findByStatusNameIgnoreCase(statusName)
                    .orElseGet(() -> assessmentStatusRepository.save(AssessmentStatus.builder()
                            .statusName(statusName)
                            .build()));
        }
    }
}
