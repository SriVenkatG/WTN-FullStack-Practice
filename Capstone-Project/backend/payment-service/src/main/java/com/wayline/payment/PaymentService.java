package com.wayline.payment;
import com.wayline.shared.ApiError;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
    private final PaymentRepository repository;
    PaymentService(PaymentRepository repository){this.repository=repository;}
    @Transactional
    public PaymentRecord charge(String reference,String passengerId,BigDecimal amount,String method,boolean approve){
        PaymentRecord payment=repository.lock(reference).orElseGet(PaymentRecord::new);
        if(payment.bookingReference!=null){
            if(!passengerId.equals(payment.passengerId)||amount.compareTo(payment.amount)!=0)throw ApiError.conflict("Payment details do not match reservation.");
            if("SUCCESS".equals(payment.status))return payment;
            if("REFUNDED".equals(payment.status))throw ApiError.conflict("This payment has already been refunded.");
        } else {
            payment.bookingReference=reference;payment.passengerId=passengerId;payment.amount=amount;payment.createdAt=Instant.now();
        }
        payment.method=method;payment.updatedAt=Instant.now();
        payment.status=approve?"SUCCESS":"FAILED";
        if(approve)payment.transactionReference="TEST-PAY-"+UUID.randomUUID().toString().substring(0,12).toUpperCase();
        return repository.save(payment);
    }
    @Transactional
    public PaymentRecord refund(String reference){
        PaymentRecord p=repository.lock(reference).orElseThrow(()->ApiError.missing("Payment not found."));
        if("REFUNDED".equals(p.status))return p;
        if(!"SUCCESS".equals(p.status))throw ApiError.conflict("Only successful payments can be refunded.");
        p.status="REFUNDED";p.refundReference="TEST-REF-"+UUID.randomUUID().toString().substring(0,12).toUpperCase();p.updatedAt=Instant.now();return p;
    }
    public PaymentRecord get(String reference){return repository.findById(reference).orElseThrow(()->ApiError.missing("Payment not found."));}
}
