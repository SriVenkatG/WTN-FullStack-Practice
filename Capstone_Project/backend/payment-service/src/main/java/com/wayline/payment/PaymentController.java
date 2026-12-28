package com.wayline.payment;
import com.wayline.shared.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
@RestController
public class PaymentController {
    private final PaymentService service;
    private final PaymentRepository repository;
    PaymentController(PaymentService service,PaymentRepository repository){this.service=service;this.repository=repository;}
    record Charge(@NotBlank String reference,@NotBlank String passengerId,@NotNull @DecimalMin("1") BigDecimal amount,
        @NotBlank @Pattern(regexp="UPI|CARD|NET_BANKING") String method,boolean approve){}
    @PostMapping("/internal/payments/charge") public PaymentRecord charge(@Valid @RequestBody Charge c){return service.charge(c.reference(),c.passengerId(),c.amount(),c.method(),c.approve());}
    @PostMapping("/internal/payments/{reference}/refund") public PaymentRecord refund(@PathVariable String reference){return service.refund(reference);}
    @GetMapping("/internal/payments/{reference}") public Object internal(@PathVariable String reference){return repository.findById(reference).<Object>map(p->p).orElseGet(()->java.util.Map.of("bookingReference",reference,"status","NOT_FOUND"));}
    @GetMapping("/api/payments/{reference}") public PaymentRecord payment(@PathVariable String reference,@AuthenticationPrincipal JwtService.User user){
        PaymentRecord record=service.get(reference);
        if(!"ADMIN".equals(user.role())&&!record.passengerId.equals(user.id()))throw ApiError.forbidden("This payment belongs to another passenger.");
        return record;
    }
    @GetMapping("/api/payments") @PreAuthorize("hasRole('ADMIN')")
    public List<PaymentRecord> all(){return repository.findAll();}
}
