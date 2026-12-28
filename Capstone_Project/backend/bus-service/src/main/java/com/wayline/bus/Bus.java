package com.wayline.bus;
import jakarta.persistence.*;
@Entity
@Table(name="buses")
public class Bus {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,unique=true,length=25) public String registration;
    @ManyToOne(optional=false,fetch=FetchType.EAGER) public Operator operator;
    @Column(nullable=false,length=40) public String type;
    @Column(nullable=false) public int capacity;
    public boolean active=true;
    protected Bus(){}
}
