package com.arch.design.hexagonal.domain;

/** Thrown when a business rule is violated. */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
