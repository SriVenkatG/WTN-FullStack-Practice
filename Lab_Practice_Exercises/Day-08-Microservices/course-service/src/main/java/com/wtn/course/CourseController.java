package com.wtn.course;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;
@RestController @RequestMapping("/courses")
public class CourseController {
    private final CourseService service;
    public CourseController(CourseService service){this.service=service;}
    @GetMapping public List<Course> all(){return service.all();}
    @GetMapping("/{id}") public Course get(@PathVariable Long id){return service.get(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Course add(@Valid @RequestBody Course input){return service.add(input);}
    @PutMapping("/{id}") public Course update(@PathVariable Long id,@Valid @RequestBody Course input){return service.update(id,input);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
