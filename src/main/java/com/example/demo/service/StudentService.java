package com.example.demo.service;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.demo.dto.CourseRequest;
import com.example.demo.dto.CourseResponse;
import com.example.demo.dto.StudentRequest;
import com.example.demo.dto.StudentResponse;
import com.example.demo.entity.Course;
import com.example.demo.entity.Student;
import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.StudentRepository;

@Service
public class StudentService {
    private final StudentRepository repository;
    private final CourseRepository courseRepository;
    
    public StudentService(StudentRepository repository, CourseRepository courseRepository) {
        this.repository = repository;
        this.courseRepository = courseRepository;
    }
    @CachePut(value = "students", key = "#result.id")
    public StudentResponse createStudent(String name, List<CourseRequest> courseRequests) {
        if (courseRequests != null && courseRequests.size() > 5) {
            throw new IllegalArgumentException("A student can enroll in a maximum of 5 courses");
        }
        List<Course> courses = List.of();
        if (courseRequests != null && !courseRequests.isEmpty()) {
            List<Long> courseIds = courseRequests.stream()
                .map(CourseRequest::getCourseId)
                .collect(Collectors.toList());
            courses = courseRepository.findAllById(courseIds);
        }
        
        Student student = new Student(name, courses);
        Student saved = repository.save(student);
        
        List<CourseResponse> savedCourses = saved.getCourses().stream()
            .map(course -> new CourseResponse(course.getId(), course.getName()))
            .collect(Collectors.toList());
            
        return new StudentResponse(saved.getId(), saved.getName(), savedCourses);
    }

    @Cacheable(value = "students", key = "#id")
    public StudentResponse getStudentById(Long id) {
        Student student = repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        List<CourseResponse> courses = student.getCourses().stream().map(course -> new CourseResponse
            (course.getId(), course.getName())).toList();
        return new StudentResponse(student.getId(), student.getName(), courses);
    }   

    @CacheEvict(value = "students", key = "#id")
    public void deleteStudent(Long id) {
        Student student = repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        repository.delete(student);
    }

    @CachePut(value = "students", key = "#id")
    public StudentResponse updateStudent(Long id, StudentRequest studentRequest) {
        Student existing = repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));

        existing.setName(studentRequest.getName());

        if (studentRequest.getCourses() != null) {
            if (studentRequest.getCourses().size() > 5) {
                throw new IllegalArgumentException("A student can enroll in a maximum of 5 courses");
            }
            List<Long> courseIds = studentRequest.getCourses().stream()
                .map(CourseRequest::getCourseId)
                .collect(Collectors.toList());
            List<Course> courses = courseRepository.findAllById(courseIds);
            existing.setCourses(courses);
        }

        Student updated = repository.save(existing);
        List<CourseResponse> courseResponses = updated.getCourses() != null ? 
            updated.getCourses().stream().map(course -> new CourseResponse(course.getId(), course.getName())).toList() : 
            List.of();
        return new StudentResponse(updated.getId(), updated.getName(), courseResponses);
    }

    public Page<StudentResponse> getStudents(Pageable pageable) {
        return repository.findAll(pageable).map(student -> new StudentResponse(
            student.getId(), student.getName(), student.getCourses().stream().map(
                course -> new CourseResponse(course.getId(), course.getName())).toList()));
    }

    public Page<StudentResponse> searchStudents(String name, Pageable pageable) {
        Page<Student> page= repository.findByNameContaining(name, pageable);        
        return page.map(student -> new StudentResponse(
            student.getId(), student.getName(), student.getCourses().stream().map(
                course -> new CourseResponse(course.getId(), course.getName())).toList()));
    }

    public StudentResponse getStudentByUsername(String username) {
        Student student = repository.findByUsername(username)
            .orElseThrow(() -> new StudentNotFoundException("No student profile found for user: " + username));
        List<CourseResponse> courses = student.getCourses().stream()
            .map(course -> new CourseResponse(course.getId(), course.getName())).toList();
        return new StudentResponse(student.getId(), student.getName(), courses);
    }

}
