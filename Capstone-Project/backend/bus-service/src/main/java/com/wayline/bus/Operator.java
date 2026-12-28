package com.wayline.bus;
import jakarta.persistence.*;
@Entity
@Table(name="operators")
public class Operator {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,unique=true,length=100) public String name;
    @Column(nullable=false,length=180) public String email;
    @Column(nullable=false,length=20) public String phone;
    public boolean active=true;
    protected Operator(){}
    Operator(String name,String email,String phone){this.name=name;this.email=email;this.phone=phone;}
}
