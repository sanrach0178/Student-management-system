package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.CourseRequest;
import com.example.demo.dto.StudentResponse;
import com.example.demo.entity.Course;
import com.example.demo.entity.Student;
import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void createStudent_withCourses_returnsStudentResponse() {
        Course course = new Course("Mathematics");
        Student saved = new Student("John", List.of(course));

        when(courseRepository.findAllById(anyList())).thenReturn(List.of(course));
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        CourseRequest courseReq = new CourseRequest(1L);
        StudentResponse response = studentService.createStudent("John", List.of(courseReq));

        assertNotNull(response);
        assertEquals("John", response.getName());
        assertEquals(1, response.getCourses().size());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createStudent_withNoCourses_returnsStudentResponse() {
        Student saved = new Student("Jane", List.of());

        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        StudentResponse response = studentService.createStudent("Jane", null);

        assertNotNull(response);
        assertEquals("Jane", response.getName());
        assertTrue(response.getCourses().isEmpty());
    }

    @Test
    void createStudent_withTooManyCourses_throwsException() {
        List<CourseRequest> sixCourses = List.of(
            new CourseRequest(1L), new CourseRequest(2L), new CourseRequest(3L),
            new CourseRequest(4L), new CourseRequest(5L), new CourseRequest(6L)
        );

        assertThrows(IllegalArgumentException.class,
            () -> studentService.createStudent("John", sixCourses));
    }

    @Test
    void getStudentById_found_returnsStudentResponse() {
        Course course = new Course("Physics");
        Student student = new Student("Alice", List.of(course));

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        StudentResponse response = studentService.getStudentById(1L);

        assertNotNull(response);
        assertEquals("Alice", response.getName());
    }

    @Test
    void getStudentById_notFound_throwsException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
            () -> studentService.getStudentById(99L));
    }

    @Test
    void deleteStudent_found_deletesSuccessfully() {
        Student student = new Student("Bob", List.of());
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        studentService.deleteStudent(1L);

        verify(studentRepository).delete(student);
    }

    @Test
    void deleteStudent_notFound_throwsException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
            () -> studentService.deleteStudent(99L));
    }

    @Test
    void getStudentByUsername_found_returnsStudentResponse() {
        Student student = new Student("Charlie", "charlie123", List.of());
        when(studentRepository.findByUsername("charlie123")).thenReturn(Optional.of(student));

        StudentResponse response = studentService.getStudentByUsername("charlie123");

        assertNotNull(response);
        assertEquals("Charlie", response.getName());
    }

    @Test
    void getStudentByUsername_notFound_throwsException() {
        when(studentRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
            () -> studentService.getStudentByUsername("unknown"));
    }
}
