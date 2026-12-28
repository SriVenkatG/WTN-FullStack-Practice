package com.wtn.course;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @NotBlank public String name;
    @NotBlank public String department;
}
