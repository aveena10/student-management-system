package com.aveena.student_management_system.controller;

import com.aveena.student_management_system.entity.Attendance;
import com.aveena.student_management_system.entity.Enrollment;
import com.aveena.student_management_system.entity.Mark;
import com.aveena.student_management_system.entity.Student;
import com.aveena.student_management_system.service.AttendanceService;
import com.aveena.student_management_system.service.AuthService;
import com.aveena.student_management_system.service.EnrollmentService;
import com.aveena.student_management_system.service.MarkService;
import com.aveena.student_management_system.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private final AuthService authService;
    private final StudentService studentService;
    private final MarkService markService;
    private final AttendanceService attendanceService;
    private final EnrollmentService enrollmentService;

    public MeController(AuthService authService,
                        StudentService studentService,
                        MarkService markService,
                        AttendanceService attendanceService,
                        EnrollmentService enrollmentService) {
        this.authService = authService;
        this.studentService = studentService;
        this.markService = markService;
        this.attendanceService = attendanceService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/profile")
    public ResponseEntity<Student> profile(Authentication authentication) {
        return ResponseEntity.ok(studentService.getStudentById(studentId(authentication)));
    }

    @GetMapping("/enrollments")
    public ResponseEntity<List<Enrollment>> enrollments(Authentication authentication) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByStudent(studentId(authentication)));
    }

    @GetMapping("/marks")
    public ResponseEntity<List<Mark>> marks(Authentication authentication) {
        return ResponseEntity.ok(markService.getMarksByStudent(studentId(authentication)));
    }

    @GetMapping("/attendance")
    public ResponseEntity<List<Attendance>> attendance(Authentication authentication) {
        return ResponseEntity.ok(attendanceService.getAttendanceByStudent(studentId(authentication)));
    }

    @GetMapping("/attendance/subject/{subjectId}/summary")
    public ResponseEntity<Map<String, Object>> attendanceSummary(Authentication authentication,
                                                                 @PathVariable Long subjectId) {
        return ResponseEntity.ok(attendanceService.getAttendanceSummary(studentId(authentication), subjectId));
    }

    // The student id always comes from the logged-in user, never from the URL,
    // so a student can't ask for someone else's data.
    private Long studentId(Authentication authentication) {
        return authService.getLinkedStudentId(authentication.getName());
    }
}