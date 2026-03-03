package com.example.demo.dto;
import java.util.List;

public class StudentResponse {
    
    private Long id;
    private String name;
    private List<CourseResponse> courses;

    public StudentResponse(Long id, String name, List<CourseResponse> courses) {
        this.id = id;
        this.name = name;
        this.courses = courses;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<CourseResponse> getCourses() {
        return courses;
    }
}
