package com.aveena.student_management_system.repository;

import com.aveena.student_management_system.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String name, String code);

    List<Subject> findByTeacherId(Long teacherId);
}