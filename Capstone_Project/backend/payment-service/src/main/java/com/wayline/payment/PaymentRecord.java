package com.wayline.payment;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="payments")
public class PaymentRecord {
    @Id public String bookingReference;
    @Column(nullable=false) public String passengerId;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal amount;
    @Column(nullable=false,length=20) public String method;
    @Column(nullable=false,length=20) public String status;
    public String transactionReference;
    public String refundReference;
    public Instant createdAt;
    public Instant updatedAt;
    @Transient public final String mode="TEST";
    protected PaymentRecord(){}
}
