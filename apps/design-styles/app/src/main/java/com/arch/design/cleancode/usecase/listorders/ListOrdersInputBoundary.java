package com.arch.design.cleancode.usecase.listorders;

import com.arch.design.cleancode.usecase.common.OrderListOutputBoundary;

public interface ListOrdersInputBoundary {
    void execute(OrderListOutputBoundary output);
}
