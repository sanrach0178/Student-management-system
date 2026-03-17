package com.example.demo.dto;

public class CourseRequest {
    private Long id;

    public CourseRequest() {
    }

    public CourseRequest(Long id) {
        this.id = id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCourseId() {
        return id;
    }
}
