package com.aveena.student_management_system.repository;

import com.aveena.student_management_system.entity.Mark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MarkRepository extends JpaRepository<Mark, Long> {

    List<Mark> findByStudentId(Long studentId);

    List<Mark> findBySubjectId(Long subjectId);

    Optional<Mark> findByStudentIdAndSubjectIdAndExamTypeIgnoreCase(
            Long studentId, Long subjectId, String examType);
}