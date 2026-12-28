package com.wtn.course;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class CourseService {
    private final CourseRepository repository;

    public CourseService(CourseRepository repository){this.repository=repository;}
    public List<Course> all(){return repository.findAll();}
    public Course get(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Record not found"));}
    public Course add(Course input){input.id=null; Course result=repository.save(input);return result;}
    public Course update(Long id,Course input){Course current=get(id);current.name=input.name; current.department=input.department;return repository.save(current);}
    public void delete(Long id){get(id);repository.deleteById(id);}
}
