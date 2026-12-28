package com.wtn.students;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.*;
@Entity
public class Department {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(unique=true,nullable=false) public String name;
    @JsonIgnore @OneToMany(mappedBy="departmentInfo") public List<Student> students = new ArrayList<>();
}
