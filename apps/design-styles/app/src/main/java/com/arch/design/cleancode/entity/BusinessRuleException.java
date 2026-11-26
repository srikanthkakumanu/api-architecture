package com.arch.design.cleancode.entity;

/** Thrown by entities when an enterprise business rule is violated. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
