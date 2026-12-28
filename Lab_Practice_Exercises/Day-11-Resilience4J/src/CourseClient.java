package com.wtn.student;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;
@FeignClient(name="course-service")
public interface CourseClient {
    @GetMapping("/courses") List<Map<String,Object>> all();
}
