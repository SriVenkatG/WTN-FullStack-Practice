package com.wayline.booking;
import jakarta.persistence.*;
@Entity
@Table(name="seat_claims",uniqueConstraints=@UniqueConstraint(columnNames={"schedule_id","seat_number"}))
public class SeatClaim {
    @Id public String id;
    @Column(name="schedule_id",nullable=false) public long scheduleId;
    @Column(name="seat_number",nullable=false) public int seatNumber;
    @Column(nullable=false) public String bookingReference;
    protected SeatClaim(){}
    SeatClaim(long schedule,int seat,String reference){id=schedule+"-"+seat;scheduleId=schedule;seatNumber=seat;bookingReference=reference;}
}
