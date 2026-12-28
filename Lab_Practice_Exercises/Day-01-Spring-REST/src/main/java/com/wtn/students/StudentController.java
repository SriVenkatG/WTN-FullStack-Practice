package com.wtn.students;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final Map<Long, Student> students = new ConcurrentHashMap<>();
    @GetMapping public List<Student> getAll() { return students.values().stream().sorted(Comparator.comparing(Student::studentId)).toList(); }
    @GetMapping("/{id}") public Student get(@PathVariable Long id) {
        Student student = students.get(id);
        if (student == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        return student;
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Student add(@RequestBody Student student) {
        if (student.studentId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID is required");
        if (students.putIfAbsent(student.studentId(), student) != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate ID");
        return student;
    }
    @PutMapping("/{id}") public Student update(@PathVariable Long id, @RequestBody Student student) {
        Student value = new Student(id, student.studentName(), student.department(), student.email(), student.marks());
        if (students.replace(id, value) == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return value;
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) {
        if (students.remove(id) == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
