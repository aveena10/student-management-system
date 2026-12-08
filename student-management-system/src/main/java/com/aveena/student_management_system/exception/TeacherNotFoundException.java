package com.aveena.student_management_system.exception;

public class TeacherNotFoundException extends RuntimeException {

    public TeacherNotFoundException(Long id) {
        super("Teacher not found with id: " + id);
    }
}