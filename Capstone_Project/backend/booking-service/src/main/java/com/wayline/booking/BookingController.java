package com.wayline.booking;
import com.wayline.shared.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
@RestController
public class BookingController {
    private final BookingService service;
    BookingController(BookingService service){this.service=service;}
    record Hold(@NotNull Long scheduleId,@NotEmpty @Size(max=6) List<@NotNull @Min(1) Integer> seats,@NotBlank @Size(max=120) String passengerName){}
    record Pay(@NotBlank @Pattern(regexp="UPI|CARD|NET_BANKING") String method,boolean approve){}
    @GetMapping("/api/bookings/seats")
    public BookingService.SeatMap seats(@RequestParam long scheduleId){return service.availability(scheduleId);}
    @PostMapping("/api/bookings/holds") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('PASSENGER')")
    public BookingService.Ticket hold(@AuthenticationPrincipal JwtService.User user,@Valid @RequestBody Hold r){return service.hold(user,r.scheduleId(),r.seats(),r.passengerName());}
    @PostMapping("/api/bookings/{reference}/pay") @PreAuthorize("hasRole('PASSENGER')")
    public BookingService.Ticket pay(@AuthenticationPrincipal JwtService.User user,@PathVariable String reference,@Valid @RequestBody Pay r){return service.pay(user,reference,r.method(),r.approve());}
    @PostMapping("/api/bookings/{reference}/cancel") @PreAuthorize("hasRole('PASSENGER')")
    public BookingService.Ticket cancel(@AuthenticationPrincipal JwtService.User user,@PathVariable String reference){return service.cancel(user,reference);}
    @GetMapping("/api/bookings/me") @PreAuthorize("hasRole('PASSENGER')")
    public List<BookingService.Ticket> history(@AuthenticationPrincipal JwtService.User user){return service.history(user);}
    @GetMapping("/api/bookings/{reference}") public BookingService.Ticket details(@AuthenticationPrincipal JwtService.User user,@PathVariable String reference){return service.get(user,reference);}
    @GetMapping("/api/bookings/{reference}/ticket") @PreAuthorize("hasAnyRole('PASSENGER','ADMIN')")
    public ResponseEntity<byte[]> ticket(@AuthenticationPrincipal JwtService.User user,@PathVariable String reference){
        BookingService.Ticket ticket=service.get(user,reference);
        if(!"CONFIRMED".equals(ticket.status()))throw ApiError.conflict("Only confirmed bookings have a valid e-ticket.");
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+reference+".pdf\"").body(TicketPdf.render(ticket));
    }
    @GetMapping("/api/bookings") @PreAuthorize("hasRole('ADMIN')") public List<BookingService.Ticket> all(){return service.all();}
    @GetMapping("/internal/bookings/schedule/{id}/has-sales") public boolean sales(@PathVariable long id){return service.hasSales(id);}
}
