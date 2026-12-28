package com.wayline.auth;

import com.wayline.shared.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AccountRepository accounts;
    private final PasswordEncoder passwords;
    private final JwtService jwt;
    private final ServiceClient services;
    AuthService(AccountRepository accounts,PasswordEncoder passwords,JwtService jwt,ServiceClient services){
        this.accounts=accounts;this.passwords=passwords;this.jwt=jwt;this.services=services;
    }
    public record Session(String token,String id,String name,String email,String role){}
    @Transactional
    public Session register(String name,String email,String phone,String password){
        email=normalize(email);validatePassword(password);
        if(accounts.existsByEmail(email))throw ApiError.conflict("An account already exists for this email.");
        Account account=new Account(UUID.randomUUID().toString(),name.trim(),email,passwords.encode(password),"PASSENGER");
        accounts.saveAndFlush(account);
        services.post("passenger-service","/internal/passengers",Map.of("id",account.id,"name",account.name,"email",account.email,"phone",phone),Map.class);
        return session(account);
    }
    public Session login(String email,String password){
        Account account=accounts.findByEmail(normalize(email)).orElseThrow(()->new ApiError(HttpStatus.UNAUTHORIZED,"Incorrect email or password."));
        if(!passwords.matches(password,account.passwordHash))throw new ApiError(HttpStatus.UNAUTHORIZED,"Incorrect email or password.");
        return session(account);
    }
    @Transactional
    void ensureAdmin(String email,String password){
        validatePassword(password);String normalized=normalize(email);
        if(!accounts.existsByEmail(normalized))accounts.save(new Account(UUID.randomUUID().toString(),"Operations Admin",normalized,passwords.encode(password),"ADMIN"));
    }
    private Session session(Account a){
        String token=jwt.issue(new JwtService.User(a.id,a.email,a.name,a.role));
        return new Session(token,a.id,a.name,a.email,a.role);
    }
    private String normalize(String email){return email.trim().toLowerCase(Locale.ROOT);}
    private void validatePassword(String password){
        if(password.length()<8||password.getBytes(StandardCharsets.UTF_8).length>72)
            throw ApiError.bad("Password must be at least 8 characters and at most 72 UTF-8 bytes.");
    }
}
