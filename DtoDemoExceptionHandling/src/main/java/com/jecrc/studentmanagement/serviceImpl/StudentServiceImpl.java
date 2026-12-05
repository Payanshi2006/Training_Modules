
package com.jecrc.studentmanagement.serviceImpl;

import com.jecrc.studentmanagement.exception.ResourceNotFoundException;
import com.jecrc.studentmanagement.dto.StudentRequestDto;
import com.jecrc.studentmanagement.dto.StudentResponseDto;
import com.jecrc.studentmanagement.entity.Student;
import com.jecrc.studentmanagement.repository.StudentRepository;
import com.jecrc.studentmanagement.service.StudentService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    private Student mapToEntity(StudentRequestDto dto) {
        Student student = new Student();

        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setAge(dto.getAge());
        student.setRollNo(dto.getRollNo());
        student.setCourse(dto.getCourse());
        student.setSemester(dto.getSemester());
        student.setDeleted(false);

        return student;
    }

    private StudentResponseDto mapToDto(Student student) {
        StudentResponseDto dto = new StudentResponseDto();

        dto.setId(student.getId());
        dto.setName(student.getName());
        dto.setEmail(student.getEmail());
        dto.setAge(student.getAge());
        dto.setRollNo(student.getRollNo());
        dto.setCourse(student.getCourse());
        dto.setSemester(student.getSemester());

        return dto;
    }


    @Override
    public StudentResponseDto createStudent(StudentRequestDto dto) {

        if (studentRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        if (studentRepository.existsByRollNo(dto.getRollNo())) {
            throw new IllegalArgumentException("Roll number already exists");
        }

        Student student = mapToEntity(dto);
        Student savedStudent = studentRepository.save(student);

        return mapToDto(savedStudent);
    }


    @Override
    public StudentResponseDto getStudentById(Long id) {
        Student student = studentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return mapToDto(student);
    }

    @Override
    public List<StudentResponseDto> getAllStudents() {
        return studentRepository.findByDeletedFalse()
                .stream()
                .map(this::mapToDto)
                .toList();
    }


    @Override
    public StudentResponseDto updateStudent(Long id, StudentRequestDto dto) {

        Student student = studentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with ID: " + id));

        if (studentRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new IllegalArgumentException("Email already exists");
        }

        if (studentRepository.existsByRollNoAndIdNot(dto.getRollNo(), id)) {
            throw new IllegalArgumentException("Roll number already exists");
        }

        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setAge(dto.getAge());
        student.setRollNo(dto.getRollNo());
        student.setCourse(dto.getCourse());
        student.setSemester(dto.getSemester());

        Student updatedStudent = studentRepository.save(student);

        return mapToDto(updatedStudent);
    }


    @Override
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        studentRepository.delete(student);
    }

    @Override
    public void softDeleteStudent(Long id) {
        Student student = studentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        student.setDeleted(true);
        studentRepository.save(student);
    }

    @Override
    public List<StudentResponseDto> searchStudents(String name) {
        return studentRepository
                .findByNameContainingIgnoreCaseAndDeletedFalse(name)
                .stream()
                .map(this::mapToDto)
                .toList();
    }
}
