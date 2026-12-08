package com.aveena.student_management_system.service;

import com.aveena.student_management_system.config.JwtService;
import com.aveena.student_management_system.dto.AuthResponse;
import com.aveena.student_management_system.dto.LoginRequest;
import com.aveena.student_management_system.dto.RegisterRequest;
import com.aveena.student_management_system.entity.Role;
import com.aveena.student_management_system.entity.User;
import com.aveena.student_management_system.exception.InvalidCredentialsException;
import com.aveena.student_management_system.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.STUDENT); // public sign-up is always STUDENT

        User saved = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(saved), saved.getUsername(), saved.getRole().name());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return new AuthResponse(jwtService.generateToken(user), user.getUsername(), user.getRole().name());
    }
}