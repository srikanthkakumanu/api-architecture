package com.arch.design.ddd.domain;

/** Thrown when a business invariant is violated. */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
