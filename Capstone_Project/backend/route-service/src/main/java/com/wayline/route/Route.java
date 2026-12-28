package com.wayline.route;
import jakarta.persistence.*;
@Entity
@Table(name="routes",uniqueConstraints=@UniqueConstraint(columnNames={"origin","destination"}))
public class Route {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,length=80) public String origin;
    @Column(nullable=false,length=80) public String destination;
    public int distanceKm;
    public boolean active=true;
    protected Route(){}
}
