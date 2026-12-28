package com.wayline.booking;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="booking_outbox")
public class OutboxEvent {
    @Id public String id;
    @Column(nullable=false) public String eventType;
    @Column(nullable=false,length=8000) public String payload;
    public Instant createdAt;
    public Instant publishedAt;
    protected OutboxEvent(){}
    OutboxEvent(String id,String type,String payload){this.id=id;eventType=type;this.payload=payload;createdAt=Instant.now();}
}
