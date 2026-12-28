package com.wayline.notification;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="notifications",indexes=@Index(columnList="passenger_id"))
public class Notification {
    @Id public String eventId;
    @Column(name="passenger_id",nullable=false) public String passengerId;
    public String bookingReference;
    public String type;
    public String title;
    @Column(length=600) public String message;
    public boolean readFlag;
    public Instant createdAt;
    protected Notification(){}
}
