package com.wayline.booking;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
interface BookingRepository extends JpaRepository<Booking,String> {
    List<Booking> findByPassengerIdOrderByCreatedAtDesc(String passengerId);
    List<Booking> findAllByOrderByCreatedAtDesc();
    boolean existsByScheduleIdAndStatusIn(long scheduleId,Collection<String> statuses);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select b from Booking b where b.reference=:ref")
    Optional<Booking> lock(@Param("ref") String reference);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select b from Booking b where b.status='HELD' and b.expiresAt <= :now")
    List<Booking> lockExpired(@Param("now") Instant now);
}
