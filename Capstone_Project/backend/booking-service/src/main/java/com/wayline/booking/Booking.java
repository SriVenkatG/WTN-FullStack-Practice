package com.wayline.booking;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="bookings",indexes={@Index(columnList="passenger_id"),@Index(columnList="schedule_id"),@Index(columnList="status,expires_at")})
public class Booking {
    @Id public String reference;
    @Column(name="passenger_id",nullable=false) public String passengerId;
    @Column(nullable=false,length=120) public String passengerName;
    @Column(name="schedule_id",nullable=false) public long scheduleId;
    public String origin;
    public String destination;
    public String operatorName;
    public String busRegistration;
    public String busType;
    public String boardingPoint;
    public String droppingPoint;
    public LocalDateTime departure;
    public LocalDateTime arrival;
    @Column(nullable=false,length=100) public String seatCsv;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal fare;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal total;
    @Column(nullable=false,length=24) public String status;
    public String transactionReference;
    public String refundReference;
    public Instant createdAt;
    @Column(name="expires_at") public Instant expiresAt;
    public Instant updatedAt;
    protected Booking(){}
}
