package com.jecrc.CRUDSpringDemo.service;

import com.jecrc.CRUDSpringDemo.entity.Student;
import com.jecrc.CRUDSpringDemo.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {
    //1. Listen to an Endpoint
    //2. Business Logic
    //3. Finally Interact with Database
    //4. Response to Client
    private StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository){
        this.studentRepository =studentRepository;
    }
    public Student createStudent(Student studentReq){
 //        System.out.println("Inside Student Service");
//        System.out.println("Exit from Student Service");
        Student studentResp = studentRepository.save(studentReq);
        return studentReq;
    }
    public Student getStudent(Long id){
        Optional<Student> studentResp = studentRepository.findById(id);

        if(studentResp.isPresent()){
            return studentResp.get();
        }
        return null;
    }
    public List<Student> getAllStudent(){
        List<Student> studentList = studentRepository.findAll();
        return studentList;
    }
    public Student updateStudent(Long id,Student studentReq) {
        Optional<Student> existingStudent = studentRepository.findById(id);
        if (existingStudent.isEmpty()) {
            return null;
        }
        Student studentToSave = existingStudent.get();
        studentToSave.setName(studentReq.getName());
        studentToSave.setRollNo(studentReq.getRollNo());
        studentToSave.setSubject(studentReq.getSubject());
        studentToSave.setEmail(studentReq.getEmail());
        studentToSave.setAge(studentReq.getAge());

        return studentRepository.save(studentToSave);
    }
    public Boolean deleteStudent(Long id){
        Boolean isStudent= studentRepository.existsById(id);
        if(!isStudent) return false;
        studentRepository.deleteById(id);
        return true;
    }

}
