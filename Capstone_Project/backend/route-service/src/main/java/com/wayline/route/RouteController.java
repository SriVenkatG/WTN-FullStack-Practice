package com.wayline.route;
import com.wayline.shared.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
public class RouteController {
    private final RouteRepository routes;
    private final ScheduleRepository schedules;
    private final ServiceClient services;
    RouteController(RouteRepository routes,ScheduleRepository schedules,ServiceClient services){this.routes=routes;this.schedules=schedules;this.services=services;}
    public record RouteInput(@NotBlank @Size(max=80) String origin,@NotBlank @Size(max=80) String destination,@Min(1) @Max(5000) int distanceKm){}
    public record ScheduleInput(@NotNull Long routeId,@NotNull Long busId,@NotNull LocalDateTime departure,@NotNull LocalDateTime arrival,
        @NotNull @DecimalMin("1.00") @DecimalMax("50000.00") @Digits(integer=5,fraction=2) BigDecimal fare,@NotBlank @Size(max=100) String boardingPoint,@NotBlank @Size(max=100) String droppingPoint){}
    public record BusInfo(Long id,String registration,Long operatorId,String operatorName,String type,int capacity,boolean active){}
    public record ScheduleView(Long id,Long routeId,String origin,String destination,int distanceKm,long busId,String busRegistration,
        String operatorName,String busType,int capacity,LocalDateTime departure,LocalDateTime arrival,BigDecimal fare,
        String boardingPoint,String droppingPoint,boolean active){}
    @GetMapping @PreAuthorize("hasRole('ADMIN')") public List<Route> list(){return routes.findAll();}
    @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public Route create(@Valid @RequestBody RouteInput r){Route route=new Route();applyRoute(route,r);return routes.save(route);}
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @Transactional
    public Route edit(@PathVariable long id,@Valid @RequestBody RouteInput r){ensureRouteFree(id);Route route=route(id);applyRoute(route,r);return route;}
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @Transactional @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disable(@PathVariable long id){ensureRouteFree(id);route(id).active=false;}
    @GetMapping("/cities") public List<String> cities(){
        return routes.findByActiveTrue().stream().flatMap(r->java.util.stream.Stream.of(r.origin,r.destination)).distinct().sorted().toList();
    }
    @GetMapping("/schedules") @PreAuthorize("hasRole('ADMIN')") public List<ScheduleView> schedules(){return schedules.findAll().stream().map(RouteController::view).toList();}
    @PostMapping("/schedules") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public ScheduleView createSchedule(@Valid @RequestBody ScheduleInput r){Schedule s=new Schedule();apply(s,r);return view(schedules.save(s));}
    @PutMapping("/schedules/{id}") @PreAuthorize("hasRole('ADMIN')") @Transactional
    public ScheduleView editSchedule(@PathVariable long id,@Valid @RequestBody ScheduleInput r){ensureScheduleFree(id);Schedule s=schedule(id);apply(s,r);return view(s);}
    @DeleteMapping("/schedules/{id}") @PreAuthorize("hasRole('ADMIN')") @Transactional @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disableSchedule(@PathVariable long id){ensureScheduleFree(id);schedule(id).active=false;}
    @GetMapping("/search")
    public List<ScheduleView> search(@RequestParam String origin,@RequestParam String destination,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date){
        if(origin.trim().equalsIgnoreCase(destination.trim()))throw ApiError.bad("Origin and destination must be different.");
        if(date.isBefore(TravelTime.now().toLocalDate()))throw ApiError.bad("Choose today or a future travel date.");
        List<Long> ids=routes.findByOriginIgnoreCaseAndDestinationIgnoreCaseAndActiveTrue(origin.trim(),destination.trim()).stream().map(r->r.id).toList();
        LocalDateTime start=date.atStartOfDay();if(start.isBefore(TravelTime.now()))start=TravelTime.now();
        return ids.isEmpty()?List.of():schedules.findByRouteIdInAndActiveTrueAndDepartureGreaterThanEqualAndDepartureLessThanOrderByDeparture(ids,start,date.plusDays(1).atStartOfDay()).stream().map(RouteController::view).toList();
    }
    private void ensureRouteFree(long id){if(schedules.existsByRouteIdAndActiveTrueAndDepartureGreaterThan(id,TravelTime.now()))throw ApiError.conflict("Disable or reschedule future trips before editing this route.");}
    private void ensureScheduleFree(long id){
        Boolean inUse=services.get("booking-service","/internal/bookings/schedule/"+id+"/has-sales",Boolean.class);
        if(Boolean.TRUE.equals(inUse))throw ApiError.conflict("This schedule has active reservations and cannot be changed.");
    }
    private void applyRoute(Route route,RouteInput r){
        if(r.origin().trim().equalsIgnoreCase(r.destination().trim()))throw ApiError.bad("Origin and destination must be different.");
        route.origin=r.origin().trim();route.destination=r.destination().trim();route.distanceKm=r.distanceKm();
    }
    private void apply(Schedule s,ScheduleInput r){
        if(!r.departure().isAfter(TravelTime.now())||!r.arrival().isAfter(r.departure()))throw ApiError.bad("Departure must be in the future and arrival after departure.");
        Route route=route(r.routeId());if(!route.active)throw ApiError.bad("Select an active route.");
        BusInfo bus=services.get("bus-service","/internal/buses/"+r.busId(),BusInfo.class);
        if(bus==null||!bus.active())throw ApiError.bad("Select an active bus.");
        boolean overlap=s.id==null?schedules.existsByBusIdAndActiveTrueAndDepartureLessThanAndArrivalGreaterThan(bus.id(),r.arrival(),r.departure()):schedules.existsByBusIdAndActiveTrueAndDepartureLessThanAndArrivalGreaterThanAndIdNot(bus.id(),r.arrival(),r.departure(),s.id);
        if(overlap)throw ApiError.conflict("This bus already has an overlapping trip.");
        s.route=route;s.busId=bus.id();s.busRegistration=bus.registration();s.operatorName=bus.operatorName();s.busType=bus.type();s.capacity=bus.capacity();s.departure=r.departure();s.arrival=r.arrival();s.fare=r.fare();s.boardingPoint=r.boardingPoint().trim();s.droppingPoint=r.droppingPoint().trim();
    }
    static ScheduleView view(Schedule s){return new ScheduleView(s.id,s.route.id,s.route.origin,s.route.destination,s.route.distanceKm,s.busId,s.busRegistration,s.operatorName,s.busType,s.capacity,s.departure,s.arrival,s.fare,s.boardingPoint,s.droppingPoint,s.active&&s.route.active);}
    private Route route(long id){return routes.findById(id).orElseThrow(()->ApiError.missing("Route not found."));}
    private Schedule schedule(long id){return schedules.findById(id).orElseThrow(()->ApiError.missing("Schedule not found."));}
}
