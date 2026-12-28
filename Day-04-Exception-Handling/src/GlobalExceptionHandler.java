package com.wtn.students;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.*;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(StudentNotFoundException.class) @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String,String> missing(StudentNotFoundException ex) { return Map.of("message",ex.getMessage()); }
    @ExceptionHandler(DuplicateStudentException.class) @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String,String> duplicate(DuplicateStudentException ex) { return Map.of("message",ex.getMessage()); }
    @ExceptionHandler({InvalidMarksException.class,IllegalArgumentException.class}) @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String,String> invalid(RuntimeException ex) { return Map.of("message",ex.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String,String> validation(MethodArgumentNotValidException ex) {
        Map<String,String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e->errors.put(e.getField(),e.getDefaultMessage()));
        return errors;
    }
}
