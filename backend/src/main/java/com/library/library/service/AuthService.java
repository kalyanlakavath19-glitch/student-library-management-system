package com.library.library.service;

import com.library.library.dto.AuthRequest;
import com.library.library.dto.AuthResponse;
import com.library.library.dto.RegisterRequest;
import com.library.library.dto.StudentDTO;
import com.library.library.dto.StudentResponse;
import com.library.library.entity.Role;
import com.library.library.entity.Student;
import com.library.library.entity.User;
import com.library.library.exception.InvalidOperationException;
import com.library.library.exception.ResourceNotFoundException;
import com.library.library.repository.StudentRepository;
import com.library.library.repository.UserRepository;
import com.library.library.security.CustomUserDetails;
import com.library.library.security.JwtUtil;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final StudentService studentService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil,
                       UserRepository userRepository,
                       StudentRepository studentRepository,
                       StudentService studentService,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.studentService = studentService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse login(AuthRequest authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword())
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();

            Long studentId = userDetails.getStudentId();
            String token = jwtUtil.generateToken(userDetails, user.getRole().name(), user.getId(), studentId);

            return new AuthResponse(
                    token,
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole(),
                    studentId
            );
        } catch (Exception e) {
            throw new InvalidOperationException("Invalid email or password");
        }
    }

    @Transactional
    public StudentResponse registerStudent(RegisterRequest request) {
        StudentDTO dto = new StudentDTO();
        dto.setName(request.getName());
        dto.setEmail(request.getEmail());
        dto.setPassword(request.getPassword());
        dto.setRollNumber(request.getRollNumber());
        dto.setDepartment(request.getDepartment());
        dto.setYear(request.getYear());
        dto.setPhone(request.getPhone());

        return studentService.createStudent(dto);
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedDefaultAdminUser() {
        if (!userRepository.existsByEmail("admin@library.com")) {
            User admin = new User();
            admin.setName("Library Admin");
            admin.setEmail("admin@library.com");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }
}
