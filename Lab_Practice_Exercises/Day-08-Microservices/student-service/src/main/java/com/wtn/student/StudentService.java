package com.wtn.student;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class StudentService {
    private final StudentRepository repository;
    private final java.util.Optional<StudentEventProducer> events;
    public StudentService(StudentRepository repository, java.util.Optional<StudentEventProducer> events){this.repository=repository;this.events=events;}
    public List<Student> all(){return repository.findAll();}
    public Student get(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Record not found"));}
    public Student add(Student input){if(repository.existsById(input.studentId)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Student already exists"); Student result=repository.save(input);events.ifPresent(p->p.registered(result));return result;}
    public Student update(Long id,Student input){Student current=get(id);current.studentName=input.studentName; current.department=input.department; current.email=input.email; current.marks=input.marks;return repository.save(current);}
    public void delete(Long id){get(id);repository.deleteById(id);}
}
