package com.example.demo.service;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.StudentResponse;
import com.example.demo.entity.Student;
import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.dto.CourseResponse;
import com.example.demo.repository.StudentRepository;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public StudentResponse createStudent(String name) {
        Student student = new Student(name);
        Student saved = repository.save(student);
        return new StudentResponse(saved.getId(), saved.getName(), List.of());
    }

    public List<StudentResponse> getAllStudents() {
        return repository.findAll().stream().map(student -> new StudentResponse(student.getId(), student.getName(), student.getCourses().stream().map(course -> new CourseResponse(course.getId(), course.getName())).toList())).toList();
    }

    public StudentResponse getStudentById(Long id) {
        Student student = repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        List<CourseResponse> courses = student.getCourses().stream().map(course -> new CourseResponse(course.getId(), course.getName())).toList();
        return new StudentResponse(student.getId(), student.getName(), courses);
    }   

    public void deleteStudent(Long id) {
        Student student = repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        repository.delete(student);
    }

    public StudentResponse updateStudent(Long id, Student student) {
        Student existing = repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        existing.setName(student.getName());
        Student updated = repository.save(existing);
        return new StudentResponse(updated.getId(), updated.getName(), updated.getCourses().stream().map(course -> new CourseResponse(course.getId(), course.getName())).toList());
    }

}
