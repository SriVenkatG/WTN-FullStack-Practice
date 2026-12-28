package com.wtn.student;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity
public class Student {
    @Id @NotNull @Positive public Long studentId;
    @NotBlank public String studentName;
    @NotBlank public String department;
    @NotBlank @Email public String email;
    @NotNull @Min(0) @Max(100) public Integer marks;
}
