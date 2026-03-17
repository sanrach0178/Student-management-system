package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.dto.CourseResponse;
import com.example.demo.dto.StudentResponse;
import com.example.demo.service.StudentService;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void getById_returnsStudent() throws Exception {
        StudentResponse response = new StudentResponse(1L, "John",
            List.of(new CourseResponse(1L, "Mathematics")));

        when(studentService.getStudentById(1L)).thenReturn(response);

        mockMvc.perform(get("/students/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("John"))
            .andExpect(jsonPath("$.courses[0].name").value("Mathematics"));
    }

    @Test
    void createStudent_returnsCreatedStudent() throws Exception {
        StudentResponse response = new StudentResponse(1L, "Jane", List.of());

        when(studentService.createStudent(any(), any())).thenReturn(response);

        String requestBody = """
            {
                "name": "Jane",
                "courses": []
            }
            """;

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Jane"));
    }

    @Test
    void createStudent_withBlankName_returnsBadRequest() throws Exception {
        String requestBody = """
            {
                "name": "",
                "courses": []
            }
            """;

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest());
    }

    @Test
    void deleteStudent_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/students/1"))
            .andExpect(status().isNoContent());
    }

    @Test
    void updateStudent_returnsUpdatedStudent() throws Exception {
        StudentResponse response = new StudentResponse(1L, "Updated Name", List.of());

        when(studentService.updateStudent(any(), any())).thenReturn(response);

        String requestBody = """
            {
                "name": "Updated Name",
                "courses": []
            }
            """;

        mockMvc.perform(put("/students/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Updated Name"));
    }
}
