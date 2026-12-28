package com.wtn.marks;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class MarkService {
    private final MarkRepository repository;

    public MarkService(MarkRepository repository){this.repository=repository;}
    public List<Mark> all(){return repository.findAll();}
    public Mark get(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Record not found"));}
    public Mark add(Mark input){input.id=null; Mark result=repository.save(input);return result;}
    public Mark update(Long id,Mark input){Mark current=get(id);current.studentId=input.studentId; current.courseId=input.courseId; current.marks=input.marks;return repository.save(current);}
    public void delete(Long id){get(id);repository.deleteById(id);}
}
