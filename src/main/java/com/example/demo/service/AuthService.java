package com.example.demo.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.dto.LoginResponse;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Student;
import com.example.demo.entity.User;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.UserRepository;

@Service
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StudentRepository studentRepository;
    
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.studentRepository = studentRepository;
    }

    public void register(String username, String password) {
        String encodedPassword = passwordEncoder.encode(password);
        User saved= new User(username, encodedPassword, "ROLE_STUDENT");
        userRepository.save(saved);

        // Auto-create a Student profile linked to this user
        Student student = new Student(username, username, java.util.List.of());
        studentRepository.save(student);
    }

    public void registerTeacher(String username, String password) {
        String encodedPassword = passwordEncoder.encode(password);
        User saved= new User(username, encodedPassword, "ROLE_TEACHER");
        userRepository.save(saved);
    }

    public void registerAdmin(String username, String password) {
        if (userRepository.findByUsername(username).isEmpty()) {
            String encodedPassword = passwordEncoder.encode(password);
            User saved= new User(username, encodedPassword, "ROLE_ADMIN");
            userRepository.save(saved);
        }
    }

    public LoginResponse login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Invalid password");
        }

        String token = jwtService.generateToken(username, user.getRole());
        return new LoginResponse(token, user.getRole());
    }

}
