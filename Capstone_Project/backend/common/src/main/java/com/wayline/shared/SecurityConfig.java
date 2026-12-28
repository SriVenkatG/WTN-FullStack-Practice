package com.wayline.shared;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtService jwt;
    private final String internalKey;
    public SecurityConfig(JwtService jwt,@Value("${wayline.internal.key}") String internalKey) {
        this.jwt=jwt; this.internalKey=internalKey;
        if(internalKey.length()<24) throw new IllegalArgumentException("INTERNAL_KEY must contain at least 24 characters");
    }
    @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(12); }
    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)->json(res,401,"Please sign in."))
                .accessDeniedHandler((req,res,ex)->json(res,403,"Access denied.")))
            .authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/swagger-ui.html","/swagger-ui/**","/v3/api-docs/**","/error").permitAll()
                .requestMatchers(HttpMethod.POST,"/api/auth/register","/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET,"/api/routes/search","/api/routes/cities","/api/bookings/seats").permitAll()
                .requestMatchers("/internal/**").hasRole("SERVICE")
                .anyRequest().authenticated())
            .addFilterBefore(new TokenFilter(),UsernamePasswordAuthenticationFilter.class).build();
    }
    private static void json(HttpServletResponse res,int status,String message) throws IOException {
        res.setStatus(status);res.setContentType("application/json");res.getWriter().write("{\"message\":\""+message+"\"}");
    }
    private class TokenFilter extends OncePerRequestFilter {
        @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
            String supplied=req.getHeader("X-Internal-Key");
            if(req.getServletPath().startsWith("/internal/")&&supplied!=null&&MessageDigest.isEqual(supplied.getBytes(StandardCharsets.UTF_8),internalKey.getBytes(StandardCharsets.UTF_8))) {
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("service",null,List.of(new SimpleGrantedAuthority("ROLE_SERVICE"))));
            } else {
                String auth=req.getHeader("Authorization");
                if(auth!=null&&auth.startsWith("Bearer ")){
                    try { JwtService.User user=jwt.verify(auth.substring(7));
                        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user,null,List.of(new SimpleGrantedAuthority("ROLE_"+user.role()))));
                    } catch(IllegalArgumentException e){ json(res,401,"Invalid or expired session.");return; }
                }
            }
            chain.doFilter(req,res);
        }
    }
}
