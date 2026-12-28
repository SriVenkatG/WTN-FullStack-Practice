package com.wayline.booking;
import com.wayline.shared.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class BookingServiceTest {
    @Mock BookingRepository bookings;@Mock SeatRepository seats;@Mock OutboxRepository outbox;@Mock EntityManager entityManager;@Mock ServiceClient services;@Mock ObjectMapper json;
    @InjectMocks BookingService service;private AutoCloseable mocks;
    final JwtService.User user=new JwtService.User("p1","p@example.com","Passenger","PASSENGER");
    @BeforeEach void setup(){mocks=MockitoAnnotations.openMocks(this);}
    @AfterEach void cleanup() throws Exception{mocks.close();}
    BookingService.ScheduleInfo trip(){return new BookingService.ScheduleInfo(1L,1L,"Vijayawada","Hyderabad",280,1L,"AP01 AB 1234","Test Coach","AC_SEATER",40,TravelTime.now().plusDays(1),TravelTime.now().plusDays(1).plusHours(5),new BigDecimal("650"),"Bus stand","Terminal",true);}
    @Test void validatesSeatNumbers(){assertEquals(List.of(1,3),BookingService.validateSeats(List.of(3,1),40));assertThrows(ApiError.class,()->BookingService.validateSeats(List.of(1,1),40));assertThrows(ApiError.class,()->BookingService.validateSeats(List.of(41),40));assertThrows(ApiError.class,()->BookingService.validateSeats(List.of(),40));}
    @Test void reservesSeatsAndComputesAmountOnServer(){
        when(bookings.lockExpired(any())).thenReturn(List.of());when(services.get("route-service","/internal/schedules/1",BookingService.ScheduleInfo.class)).thenReturn(trip());when(seats.findByScheduleId(1L)).thenReturn(List.of());
        BookingService.Ticket ticket=service.hold(user,1,List.of(3,4),"Passenger");
        assertEquals(new BigDecimal("1300"),ticket.total());assertEquals("HELD",ticket.status());
        verify(entityManager,times(2)).persist(any(SeatClaim.class));verify(entityManager).flush();
    }
    @Test void occupiedSeatRejected(){
        when(bookings.lockExpired(any())).thenReturn(List.of());when(services.get("route-service","/internal/schedules/1",BookingService.ScheduleInfo.class)).thenReturn(trip());when(seats.findByScheduleId(1L)).thenReturn(List.of(new SeatClaim(1,3,"other")));
        assertEquals(409,assertThrows(ApiError.class,()->service.hold(user,1,List.of(3),"P")).status().value());verify(entityManager,never()).persist(any());
    }
    @Test void cannotReadSomeoneElsesBooking(){
        Booking b=new Booking();b.reference="WL-X";b.passengerId="p2";when(bookings.findById("WL-X")).thenReturn(Optional.of(b));
        assertEquals(403,assertThrows(ApiError.class,()->service.get(user,"WL-X")).status().value());
    }
    @Test void generatesRealPdf(){
        var t=trip();BookingService.Ticket ticket=new BookingService.Ticket("WL-PDF","Test",1,t.origin(),t.destination(),t.operatorName(),t.busRegistration(),t.busType(),t.boardingPoint(),t.droppingPoint(),t.departure(),t.arrival(),List.of(1),t.fare(),t.fare(),"CONFIRMED","TEST-PAY-X",null,Instant.now(),Instant.now().plusSeconds(60));
        String pdf=new String(TicketPdf.render(ticket),java.nio.charset.StandardCharsets.US_ASCII);
        assertTrue(pdf.startsWith("%PDF-1.4"));assertTrue(pdf.contains("WL-PDF"));assertTrue(pdf.contains("startxref"));
    }
}
