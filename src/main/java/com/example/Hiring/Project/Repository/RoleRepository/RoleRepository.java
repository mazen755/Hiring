package com.example.Hiring.Project.Repository.RoleRepository;

import com.example.Hiring.Project.Entity.Users.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByRoleNameIgnoreCase(String roleName);
}
