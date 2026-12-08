package com.aveena.student_management_system.service;

import com.aveena.student_management_system.entity.Attendance;
import com.aveena.student_management_system.entity.AttendanceStatus;
import com.aveena.student_management_system.entity.Student;
import com.aveena.student_management_system.entity.Subject;
import com.aveena.student_management_system.exception.AttendanceNotFoundException;
import com.aveena.student_management_system.repository.AttendanceRepository;
import com.aveena.student_management_system.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentService studentService;
    private final SubjectService subjectService;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             EnrollmentRepository enrollmentRepository,
                             StudentService studentService,
                             SubjectService subjectService) {
        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentService = studentService;
        this.subjectService = subjectService;
    }

    @Transactional
    public Attendance createAttendance(Attendance attendance) {
        Attendance newRecord = new Attendance();
        applyAndValidate(newRecord, attendance, null);
        return attendanceRepository.save(newRecord);
    }

    @Transactional(readOnly = true)
    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Attendance getAttendanceById(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException(id));
    }

    @Transactional
    public Attendance updateAttendance(Long id, Attendance updated) {
        Attendance existing = getAttendanceById(id);
        applyAndValidate(existing, updated, id);
        return attendanceRepository.save(existing);
    }

    @Transactional
    public void deleteAttendance(Long id) {
        Attendance existing = getAttendanceById(id);
        attendanceRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByStudent(Long studentId) {
        studentService.getStudentById(studentId); // clean 404 if the student doesn't exist
        return attendanceRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceBySubject(Long subjectId) {
        subjectService.getSubjectById(subjectId); // clean 404 if the subject doesn't exist
        return attendanceRepository.findBySubjectId(subjectId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getAttendanceSummary(Long studentId, Long subjectId) {
        studentService.getStudentById(studentId);
        subjectService.getSubjectById(subjectId);

        List<Attendance> records = attendanceRepository.findByStudentIdAndSubjectId(studentId, subjectId);

        long total = records.size();
        long attended = records.stream()
                .filter(r -> r.getStatus() == AttendanceStatus.PRESENT
                        || r.getStatus() == AttendanceStatus.LATE)
                .count();
        double percentage = total == 0 ? 0.0 : Math.round(attended * 10000.0 / total) / 100.0;

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("studentId", studentId);
        summary.put("subjectId", subjectId);
        summary.put("totalClasses", total);
        summary.put("attended", attended);
        summary.put("attendancePercentage", percentage);
        return summary;
    }

    // Checks the rules, then copies the values onto "target".
    // currentId is null when creating, or the record's own id when updating.
    private void applyAndValidate(Attendance target, Attendance source, Long currentId) {
        if (source.getStudent() == null || source.getStudent().getId() == null) {
            throw new IllegalArgumentException("Student id is required");
        }
        if (source.getSubject() == null || source.getSubject().getId() == null) {
            throw new IllegalArgumentException("Subject id is required");
        }

        Student student = studentService.getStudentById(source.getStudent().getId());
        Subject subject = subjectService.getSubjectById(source.getSubject().getId());

        // Rule 1: the student must be enrolled in the subject
        if (!enrollmentRepository.existsByStudentIdAndSubjectId(student.getId(), subject.getId())) {
            throw new IllegalArgumentException("Student is not enrolled in this subject");
        }

        // Rule 2: only one record per student, subject and date
        attendanceRepository.findByStudentIdAndSubjectIdAndAttendanceDate(
                        student.getId(), subject.getId(), source.getAttendanceDate())
                .ifPresent(found -> {
                    if (currentId == null || !found.getId().equals(currentId)) {
                        throw new IllegalArgumentException(
                                "Attendance for this student, subject and date already exists");
                    }
                });

        target.setStudent(student);
        target.setSubject(subject);
        target.setAttendanceDate(source.getAttendanceDate());
        target.setStatus(source.getStatus());
    }
}