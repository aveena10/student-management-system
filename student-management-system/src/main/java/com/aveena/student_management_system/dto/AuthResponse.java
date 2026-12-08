package com.aveena.student_management_system.dto;

public record AuthResponse(String token, String username, String role) {
}