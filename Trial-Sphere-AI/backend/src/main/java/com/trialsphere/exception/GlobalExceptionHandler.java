package com.trialsphere.exception;
import com.trialsphere.dto.ApiError; import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class) public ResponseEntity<ApiError> notFound(NotFoundException e){ return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(e.getMessage())); }
    @ExceptionHandler(BadRequestException.class) public ResponseEntity<ApiError> bad(BadRequestException e){ return ResponseEntity.badRequest().body(new ApiError(e.getMessage())); }
    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class) public ResponseEntity<ApiError> badCred(Exception e){ return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiError("Invalid email or password")); }
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class) public ResponseEntity<ApiError> denied(Exception e){ return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiError("Access denied")); }
    @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e){
        String msg = e.getBindingResult().getFieldErrors().stream().map(f->f.getField()+": "+f.getDefaultMessage()).collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(new ApiError(msg));
    }
    @ExceptionHandler(Exception.class) public ResponseEntity<ApiError> other(Exception e){ return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiError("Unexpected error: "+e.getMessage())); }
}
