package com.wayline.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="accounts",uniqueConstraints=@UniqueConstraint(columnNames="email"))
public class Account {
    @Id public String id;
    @Column(nullable=false,length=120) public String name;
    @Column(nullable=false,length=180) public String email;
    @Column(nullable=false,length=100) public String passwordHash;
    @Column(nullable=false,length=20) public String role;
    public Instant createdAt;
    protected Account(){}
    Account(String id,String name,String email,String passwordHash,String role){
        this.id=id;this.name=name;this.email=email;this.passwordHash=passwordHash;this.role=role;createdAt=Instant.now();
    }
}
