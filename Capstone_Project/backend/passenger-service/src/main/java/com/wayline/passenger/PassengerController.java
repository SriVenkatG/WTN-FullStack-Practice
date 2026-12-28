package com.wayline.passenger;
import com.wayline.shared.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
public class PassengerController {
    private final PassengerRepository passengers;
    PassengerController(PassengerRepository passengers){this.passengers=passengers;}
    public record NewPassenger(@NotBlank String id,@NotBlank @Size(max=120) String name,@NotBlank @Email String email,@NotBlank @Pattern(regexp="[+0-9][0-9]{9,14}") String phone){}
    public record UpdateProfile(@NotBlank @Size(max=120) String name,@NotBlank @Pattern(regexp="[+0-9][0-9]{9,14}") String phone){}
    @PostMapping("/internal/passengers") @ResponseStatus(HttpStatus.CREATED)
    public Passenger create(@Valid @RequestBody NewPassenger p){
        return passengers.findById(p.id()).orElseGet(()->passengers.save(new Passenger(p.id(),p.name(),p.email(),p.phone())));
    }
    @GetMapping("/api/passengers/me") @PreAuthorize("hasRole('PASSENGER')")
    public Passenger profile(@AuthenticationPrincipal JwtService.User user){return find(user.id());}
    @PutMapping("/api/passengers/me") @PreAuthorize("hasRole('PASSENGER')") @Transactional
    public Passenger update(@AuthenticationPrincipal JwtService.User user,@RequestBody @Valid UpdateProfile data){
        Passenger passenger=find(user.id());passenger.name=data.name().trim();passenger.phone=data.phone();return passenger;
    }
    @GetMapping("/internal/passengers/{id}") public Passenger internal(@PathVariable String id){return find(id);}
    @GetMapping("/api/passengers") @PreAuthorize("hasRole('ADMIN')")
    public List<Passenger> list(){return passengers.findAll();}
    private Passenger find(String id){return passengers.findById(id).orElseThrow(()->ApiError.missing("Passenger profile not found."));}
}
