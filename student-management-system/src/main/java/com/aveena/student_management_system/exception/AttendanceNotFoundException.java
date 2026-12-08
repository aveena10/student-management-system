package com.aveena.student_management_system.exception;

public class AttendanceNotFoundException extends RuntimeException {

    public AttendanceNotFoundException(Long id) {
        super("Attendance record not found with id: " + id);
    }
}