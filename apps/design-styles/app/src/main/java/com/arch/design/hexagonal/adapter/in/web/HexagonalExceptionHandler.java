package com.arch.design.hexagonal.adapter.in.web;

import com.arch.design.hexagonal.application.OrderNotFoundException;
import com.arch.design.hexagonal.domain.DomainException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Scoped to the hexagonal package so it never touches the other examples. */
@RestControllerAdvice(basePackages = "com.arch.design.hexagonal")
class HexagonalExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    ResponseEntity<Map<String, String>> notFound(OrderNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(DomainException.class)
    ResponseEntity<Map<String, String>> businessRule(DomainException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("error", e.getMessage()));
    }
}
