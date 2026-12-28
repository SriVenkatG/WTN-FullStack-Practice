package com.wayline.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wayline.shared.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final SeatRepository seats;
    private final OutboxRepository outbox;
    private final EntityManager entityManager;
    private final ServiceClient services;
    private final ObjectMapper json;
    BookingService(BookingRepository bookings,SeatRepository seats,OutboxRepository outbox,EntityManager entityManager,ServiceClient services,ObjectMapper json){
        this.bookings=bookings;this.seats=seats;this.outbox=outbox;this.entityManager=entityManager;this.services=services;this.json=json;
    }
    public record ScheduleInfo(Long id,Long routeId,String origin,String destination,int distanceKm,long busId,String busRegistration,
        String operatorName,String busType,int capacity,LocalDateTime departure,LocalDateTime arrival,BigDecimal fare,String boardingPoint,String droppingPoint,boolean active){}
    public record PaymentInfo(String bookingReference,String status,String transactionReference,String refundReference){}
    public record SeatMap(long scheduleId,int capacity,BigDecimal fare,List<Integer> occupied,ScheduleInfo trip){}
    public record Ticket(String reference,String passengerName,long scheduleId,String origin,String destination,String operatorName,String busRegistration,
        String busType,String boardingPoint,String droppingPoint,LocalDateTime departure,LocalDateTime arrival,List<Integer> seats,
        BigDecimal fare,BigDecimal total,String status,String transactionReference,String refundReference,Instant createdAt,Instant expiresAt){}
    @Transactional
    public SeatMap availability(long scheduleId){
        expireHolds();ScheduleInfo schedule=schedule(scheduleId);
        List<Integer> occupied=seats.findByScheduleId(scheduleId).stream().map(c->c.seatNumber).sorted().toList();
        return new SeatMap(scheduleId,schedule.capacity(),schedule.fare(),occupied,schedule);
    }
    @Transactional
    public Ticket hold(JwtService.User user,long scheduleId,List<Integer> selected,String passengerName){
        expireHolds();ScheduleInfo trip=schedule(scheduleId);
        if(!trip.active()||!trip.departure().isAfter(TravelTime.now()))throw ApiError.conflict("This trip is no longer open for reservations.");
        List<Integer> chosen=validateSeats(selected,trip.capacity());
        Set<Integer> taken=seats.findByScheduleId(scheduleId).stream().map(c->c.seatNumber).collect(Collectors.toSet());
        if(chosen.stream().anyMatch(taken::contains))throw ApiError.conflict("One or more selected seats are no longer available.");
        Booking b=new Booking();b.reference="WL-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase(Locale.ROOT);
        b.passengerId=user.id();b.passengerName=passengerName.trim();b.scheduleId=scheduleId;
        b.origin=trip.origin();b.destination=trip.destination();b.operatorName=trip.operatorName();b.busRegistration=trip.busRegistration();b.busType=trip.busType();
        b.boardingPoint=trip.boardingPoint();b.droppingPoint=trip.droppingPoint();b.departure=trip.departure();b.arrival=trip.arrival();
        b.seatCsv=chosen.stream().map(String::valueOf).collect(Collectors.joining(","));b.fare=trip.fare();b.total=trip.fare().multiply(BigDecimal.valueOf(chosen.size()));
        b.status="HELD";b.createdAt=Instant.now();b.updatedAt=b.createdAt;b.expiresAt=b.createdAt.plusSeconds(600);
        entityManager.persist(b);
        for(int seat:chosen)entityManager.persist(new SeatClaim(scheduleId,seat,b.reference));
        try { entityManager.flush(); }
        catch (jakarta.persistence.PersistenceException e) {
            for(Throwable cause=e;cause!=null;cause=cause.getCause()){
                if(cause instanceof org.hibernate.exception.ConstraintViolationException)
                    throw ApiError.conflict("One or more selected seats are no longer available.");
            }
            throw e;
        }
        return view(b);
    }
    static List<Integer> validateSeats(List<Integer> chosen,int capacity){
        if(chosen==null||chosen.isEmpty()||chosen.size()>6||chosen.stream().anyMatch(s->s==null||s<1||s>capacity)||new HashSet<>(chosen).size()!=chosen.size())
            throw ApiError.bad("Select 1 to 6 different valid seats.");
        return chosen.stream().sorted().toList();
    }
    @Transactional
    public Ticket pay(JwtService.User user,String reference,String method,boolean approve){
        Booking b=ownedLock(user,reference);
        if("CONFIRMED".equals(b.status))return view(b);
        if(!"HELD".equals(b.status)||!b.expiresAt.isAfter(Instant.now())||!b.departure.isAfter(TravelTime.now()))throw ApiError.conflict("Reservation has expired or is no longer payable.");
        PaymentInfo payment=services.post("payment-service","/internal/payments/charge",Map.of("reference",reference,"passengerId",b.passengerId,"amount",b.total,"method",method,"approve",approve),PaymentInfo.class);
        if(payment==null||!"SUCCESS".equals(payment.status()))throw ApiError.bad("Test payment declined. Choose a payment method and retry before the hold expires.");
        b.status="CONFIRMED";b.transactionReference=payment.transactionReference();b.updatedAt=Instant.now();event(b,"BOOKING_CONFIRMED");return view(b);
    }
    @Transactional
    public Ticket cancel(JwtService.User user,String reference){
        Booking b=ownedLock(user,reference);
        if("CANCELLED".equals(b.status)||"EXPIRED".equals(b.status))return view(b);
        if(!b.departure.isAfter(TravelTime.now()))throw ApiError.conflict("Trips that have departed cannot be cancelled.");
        boolean charged="CONFIRMED".equals(b.status);
        if("HELD".equals(b.status)){PaymentInfo existing=services.get("payment-service","/internal/payments/"+reference,PaymentInfo.class);charged=existing!=null&&"SUCCESS".equals(existing.status());}
        if(charged){
            PaymentInfo p=services.post("payment-service","/internal/payments/"+reference+"/refund",Map.of(),PaymentInfo.class);
            if(p==null||!"REFUNDED".equals(p.status()))throw ApiError.unavailable("Refund could not be processed. Please retry.");
            b.refundReference=p.refundReference();
        } else if(!"HELD".equals(b.status))throw ApiError.conflict("This reservation cannot be cancelled.");
        b.status="CANCELLED";b.updatedAt=Instant.now();seats.deleteByBookingReference(b.reference);event(b,"BOOKING_CANCELLED");
        return view(b);
    }
    @Transactional
    public void expireHolds(){
        for(Booking b:bookings.lockExpired(Instant.now())){
            // A payment request may have succeeded remotely just before a response timed out.
            // Resolve that uncertain state before releasing seats; if payment service is down, retry later.
            try {
                PaymentInfo p=services.get("payment-service","/internal/payments/"+b.reference,PaymentInfo.class);
                if(p!=null&&"SUCCESS".equals(p.status())){
                    b.status="CONFIRMED";b.transactionReference=p.transactionReference();b.updatedAt=Instant.now();event(b,"BOOKING_CONFIRMED");continue;
                }
            } catch(ApiError e){if(e.status().value()!=404)continue;}
            b.status="EXPIRED";b.updatedAt=Instant.now();seats.deleteByBookingReference(b.reference);
        }
    }
    @Transactional public List<Ticket> history(JwtService.User user){expireHolds();return bookings.findByPassengerIdOrderByCreatedAtDesc(user.id()).stream().map(BookingService::view).toList();}
    @Transactional public List<Ticket> all(){expireHolds();return bookings.findAllByOrderByCreatedAtDesc().stream().map(BookingService::view).toList();}
    public Ticket get(JwtService.User user,String reference){
        Booking b=bookings.findById(reference).orElseThrow(()->ApiError.missing("Booking not found."));owner(user,b);return view(b);
    }
    @Transactional public boolean hasSales(long scheduleId){expireHolds();return bookings.existsByScheduleIdAndStatusIn(scheduleId,List.of("HELD","CONFIRMED"));}
    private Booking ownedLock(JwtService.User user,String reference){Booking b=bookings.lock(reference).orElseThrow(()->ApiError.missing("Booking not found."));owner(user,b);return b;}
    private void owner(JwtService.User user,Booking b){if(!b.passengerId.equals(user.id())&&!"ADMIN".equals(user.role()))throw ApiError.forbidden("This booking belongs to a different passenger.");}
    private ScheduleInfo schedule(long id){ScheduleInfo s=services.get("route-service","/internal/schedules/"+id,ScheduleInfo.class);if(s==null)throw ApiError.missing("Schedule not found.");return s;}
    static Ticket view(Booking b){return new Ticket(b.reference,b.passengerName,b.scheduleId,b.origin,b.destination,b.operatorName,b.busRegistration,b.busType,b.boardingPoint,b.droppingPoint,b.departure,b.arrival,
        Arrays.stream(b.seatCsv.split(",")).map(Integer::parseInt).toList(),b.fare,b.total,b.status,b.transactionReference,b.refundReference,b.createdAt,b.expiresAt);}
    private void event(Booking b,String type){
        try{
            String id=UUID.randomUUID().toString();
            Map<String,Object> payload=new LinkedHashMap<>();payload.put("eventId",id);payload.put("type",type);payload.put("passengerId",b.passengerId);payload.put("reference",b.reference);
            payload.put("route",b.origin+" to "+b.destination);payload.put("total",b.total);payload.put("refundReference",b.refundReference);
            outbox.save(new OutboxEvent(id,type,json.writeValueAsString(payload)));
        }catch(Exception e){throw new IllegalStateException("Could not store booking event",e);}
    }
}
