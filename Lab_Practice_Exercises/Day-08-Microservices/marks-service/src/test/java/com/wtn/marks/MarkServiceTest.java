package com.wtn.marks;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class MarkServiceTest {
    @Test void missingRecord(){
        MarkRepository repo=mock(MarkRepository.class);
        when(repo.findById(42L)).thenReturn(Optional.empty());
        MarkService service=new MarkService(repo);
        assertThrows(ResponseStatusException.class,()->service.get(42L));
    }
}
