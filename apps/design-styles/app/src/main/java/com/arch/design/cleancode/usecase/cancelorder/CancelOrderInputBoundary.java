package com.arch.design.cleancode.usecase.cancelorder;

import com.arch.design.cleancode.usecase.common.OrderOutputBoundary;

public interface CancelOrderInputBoundary {
    void execute(CancelOrderRequest request, OrderOutputBoundary output);
}
