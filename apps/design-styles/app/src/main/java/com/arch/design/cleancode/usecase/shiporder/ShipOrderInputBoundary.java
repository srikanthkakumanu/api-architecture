package com.arch.design.cleancode.usecase.shiporder;

import com.arch.design.cleancode.usecase.common.OrderOutputBoundary;

public interface ShipOrderInputBoundary {
    void execute(ShipOrderRequest request, OrderOutputBoundary output);
}
