package com.wayline.route;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
interface ScheduleRepository extends JpaRepository<Schedule,Long>{
    List<Schedule> findByRouteIdInAndActiveTrueAndDepartureGreaterThanEqualAndDepartureLessThanOrderByDeparture(List<Long> ids,LocalDateTime start,LocalDateTime end);
    boolean existsByBusIdAndActiveTrueAndDepartureLessThanAndArrivalGreaterThan(long busId,LocalDateTime end,LocalDateTime start);
    boolean existsByBusIdAndActiveTrueAndDepartureLessThanAndArrivalGreaterThanAndIdNot(long busId,LocalDateTime end,LocalDateTime start,long id);
    boolean existsByBusIdAndActiveTrueAndDepartureGreaterThan(long busId,LocalDateTime departure);
    boolean existsByRouteIdAndActiveTrueAndDepartureGreaterThan(Long id,LocalDateTime departure);
}
