package com.wtn.students;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.*;

@Entity
public class Student {
    @Id @NotNull @Positive public Long studentId;
    @NotBlank public String studentName;
    @NotBlank public String department;
    @Email @NotBlank public String email;
    @NotNull @Min(0) @Max(100) public Integer marks;
    @OneToOne(cascade=CascadeType.ALL, orphanRemoval=true) public Address address;
    @ManyToOne @JoinColumn(name="department_id") public Department departmentInfo;
    @ManyToMany @JoinTable(name="student_courses",
        joinColumns=@JoinColumn(name="student_id"),inverseJoinColumns=@JoinColumn(name="course_id"))
    public Set<Course> courses = new HashSet<>();
    public Student() {}
    public Student(Long id,String name,String department,String email,Integer marks) {
        this.studentId=id; this.studentName=name; this.department=department; this.email=email; this.marks=marks;
    }
}
