package com.wayline.shared;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ErrorAdvice {
    private static final Logger log = LoggerFactory.getLogger(ErrorAdvice.class);
    @ExceptionHandler(ApiError.class)
    public ResponseEntity<Map<String,String>> api(ApiError e) {
        return ResponseEntity.status(e.status()).body(Map.of("message",e.getMessage()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> invalid(MethodArgumentNotValidException e) {
        Map<String,String> fields = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(err -> fields.put(err.getField(),err.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("message","Please check the highlighted fields.","fields",fields));
    }
    @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String,String>> malformed() { return ResponseEntity.badRequest().body(Map.of("message","Invalid request format")); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String,String>> duplicate() { return ResponseEntity.status(409).body(Map.of("message","A conflicting record already exists. Please refresh and retry.")); }
    @ExceptionHandler({PessimisticLockingFailureException.class,jakarta.persistence.PessimisticLockException.class,jakarta.persistence.LockTimeoutException.class})
    public ResponseEntity<Map<String,String>> concurrent() { return ResponseEntity.status(409).body(Map.of("message","The record is being modified. Refresh and retry.")); }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String,String>> denied() { return ResponseEntity.status(403).body(Map.of("message","You do not have permission for this action.")); }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,String>> unexpected(Exception e) {
        log.error("Request failed",e);
        return ResponseEntity.internalServerError().body(Map.of("message","Something went wrong. Please retry."));
    }
}
