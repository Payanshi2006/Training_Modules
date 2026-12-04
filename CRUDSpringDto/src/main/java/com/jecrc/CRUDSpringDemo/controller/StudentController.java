package com.jecrc.CRUDSpringDemo.controller;

import com.jecrc.CRUDSpringDemo.dto.UpdateStudentRequestDto;
import com.jecrc.CRUDSpringDemo.dto.CreateStudentResponseDto;
import com.jecrc.CRUDSpringDemo.dto.CreateStudentRequestDto;
import com.jecrc.CRUDSpringDemo.dto.UpdateStudentResponseDto;
import com.jecrc.CRUDSpringDemo.entity.Student;
import com.jecrc.CRUDSpringDemo.service.StudentService;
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

    @PostMapping("/create")
    public ResponseEntity<CreateStudentResponseDto> createStudent(
            @Valid @RequestBody CreateStudentRequestDto createStudentRequestDto) {

//        Student createdStudent = studentService.createStudent(student);
        CreateStudentResponseDto response = studentService.createStudent(createStudentRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Student> getStudent(
            @PathVariable long id) {

        Student student = studentService.getStudent(id);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(student);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<CreateStudentResponseDto>> getAllStudent() {

        List<CreateStudentResponseDto> students = studentService.getAllStudent();

        return ResponseEntity.ok(students);
    }

//    @PutMapping("/update/{id}")
//    public ResponseEntity<Student> updateStudent(
//            @PathVariable long id,
//            @RequestBody Student student) {
//
//        Student updatedStudent =
//                studentService.updateStudent(id, student);
//
//        if (updatedStudent == null) {
//            return ResponseEntity.notFound().build();
//        }
//
//        return ResponseEntity.ok(updatedStudent);
//    }

    @PutMapping("/update")
    public ResponseEntity<UpdateStudentResponseDto> updateStudent(@RequestParam Long id,
                                                                  @RequestBody UpdateStudentRequestDto studentReq) {

        UpdateStudentResponseDto studentResp =
                studentService.updateStudent(id, studentReq);

        if (studentResp == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(studentResp);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable long id) {

        Boolean isDeleted = studentService.deleteStudent(id);

        if (!isDeleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                "Student soft deleted successfully"
        );
    }
    @PatchMapping("/delete-soft")
    public ResponseEntity<String> deleteStudentSoftly(@RequestParam Long id) {
        Boolean isDeleted = studentService.deleteStudentSoftly(id);

        if(!isDeleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok("Record deleted");
    }
}