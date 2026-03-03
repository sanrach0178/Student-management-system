package com.example.demo.dto;

public class CourseResponse {
    private Long id;
    private String name;

    public CourseResponse(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }


}
