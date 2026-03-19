package com.example.demo.dto;
import java.io.Serializable;

public class CourseResponse implements Serializable {
    private static final long serialVersionUID = 1L;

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
