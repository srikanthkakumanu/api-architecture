package com.arch.design.cleancode.usecase.vieworder;

import com.arch.design.cleancode.usecase.common.OrderOutputBoundary;

public interface ViewOrderInputBoundary {
    void execute(ViewOrderRequest request, OrderOutputBoundary output);
}
