package com.wtn.student;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class StudentServiceTest {
    @Test void missingRecord(){
        StudentRepository repo=mock(StudentRepository.class);
        when(repo.findById(42L)).thenReturn(Optional.empty());
        StudentService service=new StudentService(repo, Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.get(42L));
    }
}
