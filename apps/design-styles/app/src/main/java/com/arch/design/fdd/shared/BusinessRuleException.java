package com.arch.design.fdd.shared;

/** Thrown by a feature handler when a business rule is violated. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
