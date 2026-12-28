package com.wayline.bus;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(scanBasePackages={"com.wayline.shared","com.wayline.bus"})
public class BusServiceApplication {
    public static void main(String[] args) { SpringApplication.run(BusServiceApplication.class,args); }
}
