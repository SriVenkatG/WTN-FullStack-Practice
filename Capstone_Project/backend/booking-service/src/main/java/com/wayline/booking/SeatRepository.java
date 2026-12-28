package com.wayline.booking;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
interface SeatRepository extends JpaRepository<SeatClaim,String>{
    List<SeatClaim> findByScheduleId(long scheduleId);
    List<SeatClaim> findByBookingReference(String reference);
    void deleteByBookingReference(String reference);
}
