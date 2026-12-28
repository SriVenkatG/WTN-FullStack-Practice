package com.wtn.students;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.*;
@Entity
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String name;
    @JsonIgnore @ManyToMany(mappedBy="courses") public Set<Student> students = new HashSet<>();
}
