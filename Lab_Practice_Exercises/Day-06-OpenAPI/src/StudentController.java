package com.wtn.students;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.util.List;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins={"http://localhost:5173","http://localhost:4200","http://127.0.0.1:5173","http://127.0.0.1:4200"})
public class StudentController {
    private final StudentService service;
    private final StudentRepository repository;
    public StudentController(StudentService service, StudentRepository repository) { this.service=service;this.repository=repository; }
    @GetMapping @Operation(summary="Get all students") public List<Student> all(){return service.getAll();}
    @GetMapping("/{id}") @Operation(summary="Get student by ID",responses={@ApiResponse(responseCode="200",description="Found"),@ApiResponse(responseCode="404",description="Not found")})
    public Student get(@PathVariable Long id){return service.get(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Register a student",responses={@ApiResponse(responseCode="201",description="Created"),@ApiResponse(responseCode="400",description="Invalid student"),@ApiResponse(responseCode="409",description="Duplicate ID")})
    public Student add(@Valid @RequestBody Student student){return service.create(student);}
    @PutMapping("/{id}") @Operation(summary="Edit student",responses={@ApiResponse(responseCode="200",description="Updated"),@ApiResponse(responseCode="404",description="Not found")})
    public Student update(@PathVariable Long id,@Valid @RequestBody Student student){return service.update(id,student);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Delete student",responses={@ApiResponse(responseCode="204",description="Deleted"),@ApiResponse(responseCode="404",description="Not found")})
    public void delete(@PathVariable Long id){service.delete(id);}
    @GetMapping("/department/{name}") public List<Student> department(@PathVariable String name){return repository.findByDepartment(name);}
    @GetMapping("/name/{name}") public List<Student> byName(@PathVariable String name){return repository.findByStudentName(name);}
    @GetMapping("/above/{marks}") public List<Student> above(@PathVariable int marks){return repository.findByMarksGreaterThan(marks);}
    @GetMapping("/merit") public List<Student> merit(@RequestParam(defaultValue="75") int minimum){return repository.findMeritStudents(minimum);}
    @GetMapping("/page") public Page<Student> page(@RequestParam(required=false) String department,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="5") int size,@RequestParam(defaultValue="studentName") String sort){return service.page(department,page,size,sort);}
}
