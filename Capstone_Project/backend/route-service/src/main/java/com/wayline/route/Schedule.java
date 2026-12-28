package com.wayline.route;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
@Entity
@Table(name="schedules",indexes={@Index(columnList="departure"),@Index(columnList="bus_id")})
public class Schedule {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) public Route route;
    @Column(name="bus_id") public long busId;
    @Column(nullable=false,length=25) public String busRegistration;
    @Column(nullable=false,length=100) public String operatorName;
    @Column(nullable=false,length=40) public String busType;
    public int capacity;
    @Column(nullable=false) public LocalDateTime departure;
    @Column(nullable=false) public LocalDateTime arrival;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal fare;
    @Column(nullable=false,length=100) public String boardingPoint;
    @Column(nullable=false,length=100) public String droppingPoint;
    public boolean active=true;
    protected Schedule(){}
}
