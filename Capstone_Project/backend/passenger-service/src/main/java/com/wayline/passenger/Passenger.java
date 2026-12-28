package com.wayline.passenger;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="passengers")
public class Passenger {
    @Id public String id;
    @Column(nullable=false,length=120) public String name;
    @Column(nullable=false,unique=true,length=180) public String email;
    @Column(nullable=false,length=20) public String phone;
    public Instant registeredAt;
    protected Passenger(){}
    Passenger(String id,String name,String email,String phone){this.id=id;this.name=name;this.email=email;this.phone=phone;registeredAt=Instant.now();}
}
