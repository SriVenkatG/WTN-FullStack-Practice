package com.wtn.students;
import jakarta.persistence.*;
@Entity
public class Address {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String city;
    public String street;
    public String pinCode;
}
