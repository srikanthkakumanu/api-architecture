package com.arch.design.cleancode.usecase.common;

/** Output boundary for use cases that return a single order. Implemented by a presenter. */
public interface OrderOutputBoundary {
    void present(OrderResult result);
}
