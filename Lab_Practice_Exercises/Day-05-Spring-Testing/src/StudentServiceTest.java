package com.wtn.students;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repository;
    @InjectMocks StudentService service;
    Student sample=new Student(1L,"Anu","CSE","anu@example.com",85);
    @Test void createsStudent(){
        when(repository.existsById(1L)).thenReturn(false);
        when(repository.save(sample)).thenReturn(sample);
        assertEquals("Anu",service.create(sample).studentName);verify(repository).save(sample);
    }
    @Test void retrievesStudent(){when(repository.findById(1L)).thenReturn(Optional.of(sample));assertEquals(sample,service.get(1L));}
    @Test void missingStudent(){when(repository.findById(2L)).thenReturn(Optional.empty());assertThrows(StudentNotFoundException.class,()->service.get(2L));}
    @Test void deletesStudent(){when(repository.existsById(1L)).thenReturn(true);service.delete(1L);verify(repository).deleteById(1L);}
    @Test void duplicate(){when(repository.existsById(1L)).thenReturn(true);assertThrows(DuplicateStudentException.class,()->service.create(sample));}
    @Test void badMarks(){sample.marks=101;assertThrows(InvalidMarksException.class,()->service.create(sample));}
}
