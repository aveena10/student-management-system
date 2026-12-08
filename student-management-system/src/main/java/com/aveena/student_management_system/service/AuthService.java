package com.aveena.student_management_system.service;

import com.aveena.student_management_system.config.JwtService;
import com.aveena.student_management_system.dto.AuthResponse;
import com.aveena.student_management_system.dto.CreateUserRequest;
import com.aveena.student_management_system.dto.LoginRequest;
import com.aveena.student_management_system.dto.RegisterRequest;
import com.aveena.student_management_system.entity.Role;
import com.aveena.student_management_system.entity.Student;
import com.aveena.student_management_system.entity.User;
import com.aveena.student_management_system.exception.InvalidCredentialsException;
import com.aveena.student_management_system.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StudentService studentService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       StudentService studentService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.studentService = studentService;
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

    @Transactional
    public Map<String, Object> createUser(CreateUserRequest request) {
        String username = request.username().trim();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());

        if (request.studentId() != null) {
            if (request.role() != Role.STUDENT) {
                throw new IllegalArgumentException("Only STUDENT users can be linked to a student record");
            }
            user.setStudent(findLinkableStudent(request.studentId()));
        }

        return toMap(userRepository.save(user));
    }

    @Transactional
    public Map<String, Object> linkStudent(String username, Long studentId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        if (user.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("Only STUDENT users can be linked to a student record");
        }

        user.setStudent(findLinkableStudent(studentId));
        return toMap(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public Long getLinkedStudentId(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(InvalidCredentialsException::new);

        if (user.getStudent() == null) {
            throw new IllegalArgumentException("Your account is not linked to a student record yet. Ask an admin.");
        }
        return user.getStudent().getId();
    }

    private Student findLinkableStudent(Long studentId) {
        Student student = studentService.getStudentById(studentId); // 404 if missing
        if (userRepository.existsByStudentId(studentId)) {
            throw new IllegalArgumentException("This student is already linked to a login");
        }
        return student;
    }

    private Map<String, Object> toMap(User user) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("role", user.getRole().name());
        result.put("studentId", user.getStudent() == null ? null : user.getStudent().getId());
        return result;
    }
}