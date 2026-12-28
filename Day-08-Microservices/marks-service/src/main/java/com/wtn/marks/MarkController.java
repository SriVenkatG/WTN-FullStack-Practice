package com.wtn.marks;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;
@RestController @RequestMapping("/marks")
public class MarkController {
    private final MarkService service;
    public MarkController(MarkService service){this.service=service;}
    @GetMapping public List<Mark> all(){return service.all();}
    @GetMapping("/{id}") public Mark get(@PathVariable Long id){return service.get(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mark add(@Valid @RequestBody Mark input){return service.add(input);}
    @PutMapping("/{id}") public Mark update(@PathVariable Long id,@Valid @RequestBody Mark input){return service.update(id,input);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
