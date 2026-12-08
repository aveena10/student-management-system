package com.aveena.student_management_system.service;

import com.aveena.student_management_system.entity.Mark;
import com.aveena.student_management_system.entity.Student;
import com.aveena.student_management_system.entity.Subject;
import com.aveena.student_management_system.exception.MarkNotFoundException;
import com.aveena.student_management_system.repository.EnrollmentRepository;
import com.aveena.student_management_system.repository.MarkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MarkService {

    private final MarkRepository markRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentService studentService;
    private final SubjectService subjectService;

    public MarkService(MarkRepository markRepository,
                       EnrollmentRepository enrollmentRepository,
                       StudentService studentService,
                       SubjectService subjectService) {
        this.markRepository = markRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentService = studentService;
        this.subjectService = subjectService;
    }

    @Transactional
    public Mark createMark(Mark mark) {
        Mark newMark = new Mark();
        applyAndValidate(newMark, mark, null);
        return markRepository.save(newMark);
    }

    @Transactional(readOnly = true)
    public List<Mark> getAllMarks() {
        return markRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Mark getMarkById(Long id) {
        return markRepository.findById(id)
                .orElseThrow(() -> new MarkNotFoundException(id));
    }

    @Transactional
    public Mark updateMark(Long id, Mark updatedMark) {
        Mark existingMark = getMarkById(id);
        applyAndValidate(existingMark, updatedMark, id);
        return markRepository.save(existingMark);
    }

    @Transactional
    public void deleteMark(Long id) {
        Mark existingMark = getMarkById(id);
        markRepository.delete(existingMark);
    }

    @Transactional(readOnly = true)
    public List<Mark> getMarksByStudent(Long studentId) {
        studentService.getStudentById(studentId); // clean 404 if the student doesn't exist
        return markRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Mark> getMarksBySubject(Long subjectId) {
        subjectService.getSubjectById(subjectId); // clean 404 if the subject doesn't exist
        return markRepository.findBySubjectId(subjectId);
    }

    // Checks all the rules, then copies the values onto "target".
    // currentId is null when creating, or the mark's own id when updating.
    private void applyAndValidate(Mark target, Mark source, Long currentId) {
        if (source.getStudent() == null || source.getStudent().getId() == null) {
            throw new IllegalArgumentException("Student id is required");
        }
        if (source.getSubject() == null || source.getSubject().getId() == null) {
            throw new IllegalArgumentException("Subject id is required");
        }

        Student student = studentService.getStudentById(source.getStudent().getId());
        Subject subject = subjectService.getSubjectById(source.getSubject().getId());

        // Rule 1: marks obtained cannot be more than max marks
        if (source.getMarksObtained() > source.getMaxMarks()) {
            throw new IllegalArgumentException("Marks obtained cannot be more than max marks");
        }

        // Rule 2: the student must be enrolled in the subject
        if (!enrollmentRepository.existsByStudentIdAndSubjectId(student.getId(), subject.getId())) {
            throw new IllegalArgumentException("Student is not enrolled in this subject");
        }

        // Rule 3: only one mark per student, subject and exam type
        String examType = source.getExamType().trim();
        markRepository.findByStudentIdAndSubjectIdAndExamTypeIgnoreCase(
                        student.getId(), subject.getId(), examType)
                .ifPresent(found -> {
                    if (currentId == null || !found.getId().equals(currentId)) {
                        throw new IllegalArgumentException(
                                "A mark for this student, subject and exam type already exists");
                    }
                });

        target.setStudent(student);
        target.setSubject(subject);
        target.setExamType(examType);
        target.setMarksObtained(source.getMarksObtained());
        target.setMaxMarks(source.getMaxMarks());
        target.setExamDate(source.getExamDate());
    }
}