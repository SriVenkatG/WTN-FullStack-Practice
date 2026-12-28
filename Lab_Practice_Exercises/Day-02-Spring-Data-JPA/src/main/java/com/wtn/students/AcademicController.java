package com.wtn.students;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@RestController
@RequestMapping("/academic")
public class AcademicController {
    private final StudentRepository students;
    private final CourseRepository courses;
    private final DepartmentRepository departments;
    public AcademicController(StudentRepository students,CourseRepository courses,DepartmentRepository departments) {
        this.students=students;this.courses=courses;this.departments=departments;
    }
    @GetMapping("/courses") public List<Course> courses(){return courses.findAll();}
    @PostMapping("/courses") public Course course(@RequestBody Course course){return courses.save(course);}
    @GetMapping("/departments") public List<Department> departments(){return departments.findAll();}
    @PostMapping("/departments") public Department department(@RequestBody Department dept){return departments.save(dept);}
    @PutMapping("/students/{id}/department/{deptId}") @Transactional
    public Student assignDepartment(@PathVariable Long id,@PathVariable Long deptId){
        Student s=students.findById(id).orElseThrow(StudentNotFoundException::new);
        Department d=departments.findById(deptId).orElseThrow(()->new IllegalArgumentException("Department not found"));
        s.departmentInfo=d;s.department=d.name;return students.save(s);
    }
    @PutMapping("/students/{id}/courses/{courseId}") @Transactional
    public Student assignCourse(@PathVariable Long id,@PathVariable Long courseId){
        Student s=students.findById(id).orElseThrow(StudentNotFoundException::new);
        s.courses.add(courses.findById(courseId).orElseThrow(()->new IllegalArgumentException("Course not found")));
        return students.save(s);
    }
    @PutMapping("/students/{id}/address") @Transactional
    public Student address(@PathVariable Long id,@RequestBody Address address){
        Student s=students.findById(id).orElseThrow(StudentNotFoundException::new); address.id=null;s.address=address;return students.save(s);
    }
    @GetMapping("/marks/{id}") public Map<String,Object> marks(@PathVariable Long id){
        Student s=students.findById(id).orElseThrow(StudentNotFoundException::new);return Map.of("studentId",id,"marks",s.marks);
    }
}
