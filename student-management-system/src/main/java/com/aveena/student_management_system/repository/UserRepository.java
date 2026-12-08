package com.aveena.student_management_system.repository;

import com.aveena.student_management_system.entity.Role;
import com.aveena.student_management_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByRole(Role role);

    boolean existsByStudentId(Long studentId);
}