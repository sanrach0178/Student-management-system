package com.example.demo.controller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.StudentRequest;
import com.example.demo.dto.StudentResponse;
import com.example.demo.service.StudentService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.core.context.SecurityContextHolder;



@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@RequestBody @Valid StudentRequest student) {
        StudentResponse saved = service.createStudent(student.getName(), student.getCourses());
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }   

    @GetMapping("/me")
    public StudentResponse getMyProfile() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return service.getStudentByUsername(username);
    }

    @GetMapping("/search")
    public Page<StudentResponse> searchStudents(@RequestParam String name, @ParameterObject Pageable pageable) {
        return service.searchStudents(name, pageable);
    }

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return service.getStudentById(id);
    }

    @GetMapping
    public Page<StudentResponse> getStudents(@ParameterObject Pageable pageable) {
        return service.getStudents(pageable);
    }    

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteStudent(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @RequestBody @Valid StudentRequest student) {
        return service.updateStudent(id, student);
    }
    
}
