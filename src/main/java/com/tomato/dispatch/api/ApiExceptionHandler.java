package com.tomato.dispatch.api;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.time.Instant;import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler({IllegalArgumentException.class,IllegalStateException.class})
 ResponseEntity<?> bad(RuntimeException e){return ResponseEntity.badRequest().body(Map.of("timestamp",Instant.now(),"error","BAD_REQUEST","message",e.getMessage()));}
 @ExceptionHandler(MethodArgumentNotValidException.class)
 ResponseEntity<?> validation(MethodArgumentNotValidException e){return ResponseEntity.badRequest().body(Map.of("timestamp",Instant.now(),"error","VALIDATION_ERROR","message","Request validation failed"));}
 @ExceptionHandler(NoSuchElementException.class)
 ResponseEntity<?> missing(NoSuchElementException e){return ResponseEntity.status(404).body(Map.of("timestamp",Instant.now(),"error","NOT_FOUND","message",e.getMessage()));}
}
