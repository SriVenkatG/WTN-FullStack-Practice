package com.wtn.marks;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity
public class Mark {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @NotNull @Positive public Long studentId;
    @NotNull @Positive public Long courseId;
    @NotNull @Min(0) @Max(100) public Integer marks;
}
