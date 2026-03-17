package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.dto.LoginResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_createsUserAndStudentProfile() {
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        authService.register("testuser", "password123");

        verify(userRepository).save(any(User.class));
        verify(studentRepository).save(any());
    }

    @Test
    void registerTeacher_createsTeacherUser() {
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        authService.registerTeacher("teacher1", "password123");

        verify(userRepository).save(any(User.class));
        verify(studentRepository, never()).save(any());
    }

    @Test
    void login_withValidCredentials_returnsLoginResponse() {
        User user = new User("testuser", "encodedPass", "ROLE_STUDENT");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPass")).thenReturn(true);
        when(jwtService.generateToken("testuser", "ROLE_STUDENT")).thenReturn("jwt-token-here");

        LoginResponse response = authService.login("testuser", "password123");

        assertNotNull(response);
        assertEquals("jwt-token-here", response.getToken());
        assertEquals("ROLE_STUDENT", response.getRole());
    }

    @Test
    void login_withWrongPassword_throwsBadCredentials() {
        User user = new User("testuser", "encodedPass", "ROLE_STUDENT");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "encodedPass")).thenReturn(false);

        assertThrows(BadCredentialsException.class,
            () -> authService.login("testuser", "wrongpassword"));
    }

    @Test
    void login_withNonExistentUser_throwsBadCredentials() {
        when(userRepository.findByUsername("nouser")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class,
            () -> authService.login("nouser", "password123"));
    }

    @Test
    void registerAdmin_whenUserDoesNotExist_createsAdmin() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("adminpass")).thenReturn("encodedAdminPass");

        authService.registerAdmin("admin", "adminpass");

        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerAdmin_whenUserExists_doesNothing() {
        User existing = new User("admin", "pass", "ROLE_ADMIN");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(existing));

        authService.registerAdmin("admin", "adminpass");

        verify(userRepository, never()).save(any());
    }
}
