package com.wtn.course;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CourseServiceTest {
    @Test void missingRecord(){
        CourseRepository repo=mock(CourseRepository.class);
        when(repo.findById(42L)).thenReturn(Optional.empty());
        CourseService service=new CourseService(repo);
        assertThrows(ResponseStatusException.class,()->service.get(42L));
    }
}
