
package com.jecrc.studentmanagement.repository;

import com.jecrc.studentmanagement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByDeletedFalse();

    Optional<Student> findByIdAndDeletedFalse(Long id);

    List<Student> findByNameContainingIgnoreCaseAndDeletedFalse(String name);

    boolean existsByEmail(String email);

    boolean existsByRollNo(String rollNo);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByRollNoAndIdNot(String rollNo, Long id);
}
