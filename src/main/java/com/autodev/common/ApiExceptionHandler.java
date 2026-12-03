package com.autodev.common;
import org.springframework.http.*;import org.springframework.web.bind.MethodArgumentNotValidException;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;import java.time.Instant;import java.util.*;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<Map<String,Object>> status(ResponseStatusException e){return body(e.getStatusCode().value(),e.getReason());}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException e){String m=e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).findFirst().orElse("Request validation failed");return body(400,m);}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,Object>> bad(IllegalArgumentException e){return body(400,e.getMessage());}
 @ExceptionHandler(Exception.class) public ResponseEntity<Map<String,Object>> unexpected(Exception e){return body(500,"Unexpected server error: "+e.getMessage());}
 private ResponseEntity<Map<String,Object>> body(int code,String msg){Map<String,Object> m=new LinkedHashMap<>();m.put("timestamp",Instant.now().toString());m.put("status",code);m.put("error",msg==null?"Request failed":msg);return ResponseEntity.status(code).body(m);}
}
