package com.wayline.payment;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
interface PaymentRepository extends JpaRepository<PaymentRecord,String>{
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from PaymentRecord p where p.bookingReference=:reference")
    Optional<PaymentRecord> lock(@Param("reference") String reference);
}
