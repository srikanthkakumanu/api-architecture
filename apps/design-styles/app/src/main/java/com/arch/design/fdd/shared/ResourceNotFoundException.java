package com.arch.design.fdd.shared;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(UUID id) {
        super("Order not found: " + id);
    }
}
