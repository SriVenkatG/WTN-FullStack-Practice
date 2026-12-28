package com.wayline.auth;

import com.wayline.shared.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    AuthController(AuthService service){this.service=service;}
    public record Register(@NotBlank @Size(max=120) String name,@NotBlank @Email @Size(max=180) String email,
        @NotBlank @Pattern(regexp="[+0-9][0-9]{9,14}") String phone,@NotBlank @Size(min=8,max=64) String password){}
    public record Login(@NotBlank @Email String email,@NotBlank @Size(max=72) String password){}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public AuthService.Session register(@Valid @RequestBody Register r){return service.register(r.name(),r.email(),r.phone(),r.password());}
    @PostMapping("/login")
    public AuthService.Session login(@Valid @RequestBody Login r){return service.login(r.email(),r.password());}
    @GetMapping("/me") public JwtService.User me(@AuthenticationPrincipal JwtService.User user){return user;}
}
@Configuration
class AdminSetup {
    @Bean ApplicationRunner createAdmin(AuthService service,@Value("${wayline.admin.email}") String email,@Value("${wayline.admin.password}") String password){
        return args->service.ensureAdmin(email,password);
    }
}
