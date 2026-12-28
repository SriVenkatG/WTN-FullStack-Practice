package com.wtn.student;
import org.springframework.web.bind.annotation.*;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import java.util.Map;
@RestController
@RequestMapping("/students")
public class CourseLookupController {
    private final CourseClient client;
    private final CircuitBreakerFactory<?,?> breaker;
    public CourseLookupController(CourseClient client,CircuitBreakerFactory<?,?> breaker){this.client=client;this.breaker=breaker;}
    @GetMapping("/courses")
    public Map<String,Object> courses(){
        return breaker.create("courses").run(
                ()->Map.<String,Object>of("available",true,"courses",client.all()),
                ex->Map.<String,Object>of("available",false,"message","Course service is temporarily unavailable"));
    }
}
