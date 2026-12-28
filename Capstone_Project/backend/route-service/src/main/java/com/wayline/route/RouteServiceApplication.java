package com.wayline.route;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(scanBasePackages={"com.wayline.shared","com.wayline.route"})
public class RouteServiceApplication {
    public static void main(String[] args) { SpringApplication.run(RouteServiceApplication.class,args); }
}
