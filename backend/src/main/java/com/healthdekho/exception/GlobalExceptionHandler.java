package com.healthdekho.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.OffsetDateTime;
import java.util.stream.Collectors;
@RestControllerAdvice
public class GlobalExceptionHandler {
   public record ErrorResponse(int status, String error, String message, OffsetDateTime timestamp) {}
   @ExceptionHandler(ResourceNotFoundException.class)
   public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
       return ResponseEntity.status(HttpStatus.NOT_FOUND)
               .body(new ErrorResponse(404, "Not Found", ex.getMessage(), OffsetDateTime.now()));
   }
   @ExceptionHandler(BusinessRuleException.class)
   public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException ex) {
       return ResponseEntity.status(HttpStatus.BAD_REQUEST)
               .body(new ErrorResponse(400, "Business Rule Violation", ex.getMessage(), OffsetDateTime.now()));
   }
   @ExceptionHandler(MethodArgumentNotValidException.class)
   public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
       String details = ex.getBindingResult().getFieldErrors().stream()
               .map(err -> err.getField() + ": " + err.getDefaultMessage())
               .collect(Collectors.joining("; "));
       return ResponseEntity.status(HttpStatus.BAD_REQUEST)
               .body(new ErrorResponse(400, "Validation Failed", details, OffsetDateTime.now()));
   }
   @ExceptionHandler(Exception.class)
   public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
       return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
               .body(new ErrorResponse(500, "Internal Server Error", ex.getMessage(), OffsetDateTime.now()));
   }
}