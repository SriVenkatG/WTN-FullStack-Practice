package com.wtn.students;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import java.util.*;

@Service
public class StudentService {
    private final StudentRepository repository;
    public StudentService(StudentRepository repository) { this.repository=repository; }
    public List<Student> getAll() { return repository.findAll(); }
    public Student get(Long id) { return repository.findById(id).orElseThrow(StudentNotFoundException::new); }
    public Student create(Student s) {
        checkMarks(s);
        if(repository.existsById(s.studentId)) throw new DuplicateStudentException();
        return repository.save(s);
    }
    @Transactional public Student update(Long id,Student input) {
        checkMarks(input);
        Student student=get(id);
        student.studentName=input.studentName; student.department=input.department;
        student.email=input.email; student.marks=input.marks;
        return repository.save(student);
    }
    public void delete(Long id) { if(!repository.existsById(id)) throw new StudentNotFoundException(); repository.deleteById(id); }
    public Page<Student> page(String department,int page,int size,String sort) {
        if(!List.of("studentName","marks","studentId").contains(sort) || page<0 || size<1 || size>100)
            throw new IllegalArgumentException("Invalid page or sort");
        Pageable pageable=PageRequest.of(page,size,Sort.by(sort));
        return department==null ? repository.findAll(pageable) : repository.findByDepartment(department,pageable);
    }
    private void checkMarks(Student s) {
        if(s.marks==null || s.marks<0 || s.marks>100) throw new InvalidMarksException();
    }
}
