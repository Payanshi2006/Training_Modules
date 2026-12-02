package com.jecrc.CRUDSpringDemo.controller;

import com.jecrc.CRUDSpringDemo.entity.Student;
import com.jecrc.CRUDSpringDemo.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private StudentService studentService;

    public StudentController(StudentService studentService){
        this.studentService = studentService;
    }
    @PostMapping("/create")
//    public String createStudent(@RequestBody Student student){
//    public Student createStudent(@RequestBody Student student){
    public ResponseEntity<Student> createStudent(@RequestBody Student student){
//        System.out.println(student.getId());
//        System.out.println(student.getEmail());
//        System.out.println("Inside Student Controller");
//        System.out.println("Exit from Student Controller");
      Student createStudent = studentService.createStudent(student);
//      return "Student Created";
//        return ResponseEntity.ok(createStudent);
//        return ResponseEntity
//                .status(201)
//                .body(createStudent);
        return  ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createStudent);

    }
    //read one student
    @GetMapping("/get/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id){
        Student studentResp = studentService.getStudent(id);
        if(studentResp==null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(studentResp);
    }
    //read all
    @GetMapping("/getAll")
    public ResponseEntity<List<Student>> getAllStudent(){
        List<Student> studentList = studentService.getAllStudent();
        if(studentList.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentList);
    }
    //update
    @PutMapping("/update/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id,@RequestBody Student studentReq){
        Student studentResp = studentService.updateStudent(id,studentReq);

        if(studentResp == null){
            return  ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentResp);
    }
    //delete
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteStudent(@PathVariable Long id){
        Boolean isDeleted = studentService.deleteStudent(id);

         if(!isDeleted){
             return ResponseEntity.notFound().build();
         }
         return ResponseEntity.ok("Record deleted");
    }
    //soft 
}
