package com.arch.design.cleancode.usecase.common;

import java.util.List;

/** Output boundary for use cases that return several orders. */
public interface OrderListOutputBoundary {
    void present(List<OrderResult> results);
}
