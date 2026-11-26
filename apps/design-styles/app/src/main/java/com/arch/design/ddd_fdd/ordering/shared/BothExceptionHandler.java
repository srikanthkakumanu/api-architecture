package com.arch.design.ddd_fdd.ordering.shared;

import com.arch.design.ddd_fdd.ordering.domain.DomainException;
import com.arch.design.ddd_fdd.ordering.domain.OrderNotFoundException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Scoped to the ddd_fdd package so it never touches the other styles' controllers. */
@RestControllerAdvice(basePackages = "com.arch.design.ddd_fdd")
class BothExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    ResponseEntity<Map<String, String>> notFound(OrderNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(DomainException.class)
    ResponseEntity<Map<String, String>> businessRule(DomainException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("error", e.getMessage()));
    }
}
