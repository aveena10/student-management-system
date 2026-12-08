package com.aveena.student_management_system.service;

import com.aveena.student_management_system.entity.Enrollment;
import com.aveena.student_management_system.entity.Student;
import com.aveena.student_management_system.entity.Subject;
import com.aveena.student_management_system.exception.EnrollmentNotFoundException;
import com.aveena.student_management_system.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentService studentService;
    private final SubjectService subjectService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentService studentService,
                             SubjectService subjectService) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentService = studentService;
        this.subjectService = subjectService;
    }

    @Transactional
    public Enrollment createEnrollment(Enrollment enrollment) {
        if (enrollment.getStudent() == null || enrollment.getStudent().getId() == null) {
            throw new IllegalArgumentException("Student id is required");
        }
        if (enrollment.getSubject() == null || enrollment.getSubject().getId() == null) {
            throw new IllegalArgumentException("Subject id is required");
        }

        Student student = studentService.getStudentById(enrollment.getStudent().getId());
        Subject subject = subjectService.getSubjectById(enrollment.getSubject().getId());

        if (enrollmentRepository.existsByStudentIdAndSubjectId(student.getId(), subject.getId())) {
            throw new IllegalArgumentException("Student is already enrolled in this subject");
        }

        Enrollment newEnrollment = new Enrollment();
        newEnrollment.setStudent(student);
        newEnrollment.setSubject(subject);
        newEnrollment.setEnrolledOn(LocalDate.now());
        return enrollmentRepository.save(newEnrollment);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException(id));
    }

    @Transactional
    public void deleteEnrollment(Long id) {
        Enrollment existing = getEnrollmentById(id);
        enrollmentRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        studentService.getStudentById(studentId); // clean 404 if the student doesn't exist
        return enrollmentRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsBySubject(Long subjectId) {
        subjectService.getSubjectById(subjectId); // clean 404 if the subject doesn't exist
        return enrollmentRepository.findBySubjectId(subjectId);
    }
}