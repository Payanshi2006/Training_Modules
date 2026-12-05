
package com.jecrc.studentmanagement.controller;

import com.jecrc.studentmanagement.dto.StudentRequestDto;
import com.jecrc.studentmanagement.dto.StudentResponseDto;
import com.jecrc.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<StudentResponseDto> createStudent(
            @Valid @RequestBody StudentRequestDto dto) {

        StudentResponseDto response = studentService.createStudent(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponseDto> getStudentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @GetMapping
    public ResponseEntity<List<StudentResponseDto>> getAllStudents() {

        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @PutMapping
    public ResponseEntity<StudentResponseDto> updateStudent(
            @RequestParam Long id,
            @Valid @RequestBody StudentRequestDto dto) {

        return ResponseEntity.ok(studentService.updateStudent(id, dto));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteStudent(@RequestParam Long id) {

        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/delete-soft")
    public ResponseEntity<String> softDeleteStudent(@RequestParam Long id) {

        studentService.softDeleteStudent(id);

        return ResponseEntity.ok("Student soft deleted successfully");
    }

    @GetMapping("/search")
    public ResponseEntity<List<StudentResponseDto>> searchStudents(
            @RequestParam String name) {

        return ResponseEntity.ok(studentService.searchStudents(name));
    }
}
