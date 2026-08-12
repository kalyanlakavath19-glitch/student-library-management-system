package com.library.library.service;

import com.library.library.dto.StudentDTO;
import com.library.library.dto.StudentResponse;
import com.library.library.entity.Role;
import com.library.library.entity.Student;
import com.library.library.entity.User;
import com.library.library.exception.DuplicateResourceException;
import com.library.library.exception.ResourceNotFoundException;
import com.library.library.repository.StudentRepository;
import com.library.library.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return mapToResponse(student);
    }

    public StudentResponse getStudentByUserId(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for User ID: " + userId));
        return mapToResponse(student);
    }

    @Transactional
    public StudentResponse createStudent(StudentDTO studentDTO) {
        if (userRepository.existsByEmail(studentDTO.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + studentDTO.getEmail());
        }

        if (studentRepository.existsByRollNumber(studentDTO.getRollNumber())) {
            throw new DuplicateResourceException("Roll number already exists: " + studentDTO.getRollNumber());
        }

        // Create associated User record (Role STUDENT)
        User user = new User();
        user.setName(studentDTO.getName());
        user.setEmail(studentDTO.getEmail());
        String rawPassword = (studentDTO.getPassword() != null && !studentDTO.getPassword().trim().isEmpty())
                ? studentDTO.getPassword() : "Student@123";
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.STUDENT);

        Student student = new Student();
        student.setRollNumber(studentDTO.getRollNumber());
        student.setDepartment(studentDTO.getDepartment());
        student.setYear(studentDTO.getYear());
        student.setPhone(studentDTO.getPhone());
        student.setUser(user);

        Student savedStudent = studentRepository.save(student);
        return mapToResponse(savedStudent);
    }

    @Transactional
    public StudentResponse updateStudent(Long id, StudentDTO studentDTO) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        User user = student.getUser();

        if (!user.getEmail().equalsIgnoreCase(studentDTO.getEmail()) && userRepository.existsByEmail(studentDTO.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + studentDTO.getEmail());
        }

        if (!student.getRollNumber().equalsIgnoreCase(studentDTO.getRollNumber()) && studentRepository.existsByRollNumber(studentDTO.getRollNumber())) {
            throw new DuplicateResourceException("Roll number already exists: " + studentDTO.getRollNumber());
        }

        user.setName(studentDTO.getName());
        user.setEmail(studentDTO.getEmail());
        if (studentDTO.getPassword() != null && !studentDTO.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(studentDTO.getPassword()));
        }

        student.setRollNumber(studentDTO.getRollNumber());
        student.setDepartment(studentDTO.getDepartment());
        student.setYear(studentDTO.getYear());
        student.setPhone(studentDTO.getPhone());

        Student updatedStudent = studentRepository.save(student);
        return mapToResponse(updatedStudent);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        studentRepository.delete(student);
    }

    private StudentResponse mapToResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getUser().getId(),
                student.getUser().getName(),
                student.getUser().getEmail(),
                student.getRollNumber(),
                student.getDepartment(),
                student.getYear(),
                student.getPhone()
        );
    }
}
