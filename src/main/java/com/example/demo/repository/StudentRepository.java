package com.example.demo.repository;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
    
    @Query("SELECT s FROM Student s JOIN FETCH s.courses WHERE s.id = :id")
    Optional<Student> findByIdWithCourses(@Param("id") Long id);

    @Query("SELECT s FROM Student s JOIN FETCH s.courses WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Student> findByNameContaining(@Param("name") String name, Pageable pageable);

    Optional<Student> findByUsername(String username);
}   