
package com.jecrc.studentmanagement.service;

import com.jecrc.studentmanagement.dto.StudentRequestDto;
import com.jecrc.studentmanagement.dto.StudentResponseDto;

import java.util.List;

public interface StudentService {

    StudentResponseDto createStudent(StudentRequestDto dto);

    StudentResponseDto getStudentById(Long id);

    List<StudentResponseDto> getAllStudents();

    StudentResponseDto updateStudent(Long id, StudentRequestDto dto);

    void deleteStudent(Long id);

    void softDeleteStudent(Long id);

    List<StudentResponseDto> searchStudents(String name);
}
