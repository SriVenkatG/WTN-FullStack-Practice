package com.wayline.bus;
import com.wayline.shared.ApiError;
import com.wayline.shared.ServiceClient;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
public class BusController {
    private final BusRepository buses;
    private final OperatorRepository operators;
    private final ServiceClient services;
    BusController(BusRepository buses,OperatorRepository operators,ServiceClient services){this.buses=buses;this.operators=operators;this.services=services;}
    public record OperatorInput(@NotBlank @Size(max=100) String name,@NotBlank @Email String email,@NotBlank @Pattern(regexp="[+0-9][0-9]{9,14}") String phone){}
    public record BusInput(@NotBlank @Size(max=25) String registration,@NotNull Long operatorId,
        @NotBlank @Pattern(regexp="AC_SEATER|NON_AC_SEATER|AC_SLEEPER") String type,@Min(12) @Max(60) int capacity){}
    public record BusView(Long id,String registration,Long operatorId,String operatorName,String type,int capacity,boolean active){}
    @GetMapping("/api/buses/operators") @PreAuthorize("hasRole('ADMIN')")
    public List<Operator> operators(){return operators.findAll();}
    @PostMapping("/api/buses/operators") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public Operator createOperator(@Valid @RequestBody OperatorInput r){return operators.save(new Operator(r.name().trim(),r.email(),r.phone()));}
    @PutMapping("/api/buses/operators/{id}") @PreAuthorize("hasRole('ADMIN')") @Transactional
    public Operator updateOperator(@PathVariable long id,@Valid @RequestBody OperatorInput r){Operator o=operator(id);o.name=r.name().trim();o.email=r.email();o.phone=r.phone();return o;}
    @DeleteMapping("/api/buses/operators/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    public void disableOperator(@PathVariable long id){for(Bus bus:buses.findByOperatorId(id))ensureNoFutureTrips(bus.id);operator(id).active=false;}
    @GetMapping("/api/buses") @PreAuthorize("hasRole('ADMIN')")
    public List<BusView> list(){return buses.findAll().stream().map(this::view).toList();}
    @PostMapping("/api/buses") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public BusView create(@RequestBody @Valid BusInput r){Bus bus=new Bus();apply(bus,r);return view(buses.save(bus));}
    @PutMapping("/api/buses/{id}") @PreAuthorize("hasRole('ADMIN')") @Transactional
    public BusView edit(@PathVariable long id,@RequestBody @Valid BusInput r){Bus b=bus(id);apply(b,r);return view(b);}
    @DeleteMapping("/api/buses/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    public void disable(@PathVariable long id){Bus b=bus(id);ensureNoFutureTrips(id);b.active=false;}
    private void ensureNoFutureTrips(long id){if(Boolean.TRUE.equals(services.get("route-service","/internal/schedules/bus/"+id+"/has-future",Boolean.class)))throw ApiError.conflict("Deactivate the bus's future schedules before deactivating this record.");}
    @GetMapping("/internal/buses/{id}") public BusView internal(@PathVariable long id){return view(bus(id));}
    private void apply(Bus bus,BusInput r){
        Operator o=operator(r.operatorId());if(!o.active)throw ApiError.bad("Select an active operator.");
        bus.registration=r.registration().trim().toUpperCase(java.util.Locale.ROOT);bus.operator=o;bus.type=r.type();bus.capacity=r.capacity();
    }
    private Bus bus(long id){return buses.findById(id).orElseThrow(()->ApiError.missing("Bus not found."));}
    private Operator operator(long id){return operators.findById(id).orElseThrow(()->ApiError.missing("Operator not found."));}
    private BusView view(Bus b){return new BusView(b.id,b.registration,b.operator.id,b.operator.name,b.type,b.capacity,b.active&&b.operator.active);}
}
