package com.wayline.route;
import com.wayline.shared.ApiError;
import com.wayline.shared.TravelTime;
import org.springframework.web.bind.annotation.*;
@RestController
class InternalRouteController {
    private final ScheduleRepository schedules;
    InternalRouteController(ScheduleRepository schedules){this.schedules=schedules;}
    @GetMapping("/internal/schedules/bus/{id}/has-future") public boolean hasFuture(@PathVariable long id){return schedules.existsByBusIdAndActiveTrueAndDepartureGreaterThan(id,TravelTime.now());}
    @GetMapping("/internal/schedules/{id}")
    public RouteController.ScheduleView get(@PathVariable long id){return schedules.findById(id).map(RouteController::view).orElseThrow(()->ApiError.missing("Schedule not found."));}
}
