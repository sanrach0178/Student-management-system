package com.example.demo.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {
        authService.register(request.getUsername(), request.getPassword());
        return "Student registered";
    }

    @PostMapping("/register-teacher")
    public String registerTeacher(@RequestBody RegisterRequest request) {
        authService.registerTeacher(request.getUsername(), request.getPassword());
        return "Teacher registered";
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody RegisterRequest request) {
        return authService.login(request.getUsername(), request.getPassword());
    }
}
