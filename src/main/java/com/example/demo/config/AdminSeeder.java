package com.example.demo.config;

import com.example.demo.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Component
public class AdminSeeder implements CommandLineRunner {

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    private final AuthService authService;

    public AdminSeeder(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Seeding default ADMIN user...");
        authService.registerAdmin(adminUsername, adminPassword);
        System.out.println("ADMIN seeded successfully. Username: " + adminUsername);
    }
}
