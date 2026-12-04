package com.jecrc.CRUDSpringDemo.dto;

import jakarta.validation.constraints.*;
import org.jspecify.annotations.NonNull;

import java.time.LocalDateTime;

public class CreateStudentRequestDto {
    @NotBlank(message = "Name cannot be null/Empty or blank")
    @Size(min = 2,max = 50)
    private String name;

    @NonNull
    @Min(value = 18)
    private Integer age;
    @Email
    private String email;
    @NotEmpty
    private int rollNo;
    @NotBlank
    private String subject;
    private LocalDateTime createdAt ;
    private LocalDateTime updatedAt;

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return age;
    }

    public int getRollNo() {
        return rollNo;
    }

    public String getSubject() {
        return subject;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setRollNo(int rollNo) {
        this.rollNo = rollNo;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
