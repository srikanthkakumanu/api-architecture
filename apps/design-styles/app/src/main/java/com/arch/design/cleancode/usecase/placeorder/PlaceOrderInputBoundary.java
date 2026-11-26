package com.arch.design.cleancode.usecase.placeorder;

import com.arch.design.cleancode.usecase.common.OrderOutputBoundary;

/** Input boundary: what the controller is allowed to call. */
public interface PlaceOrderInputBoundary {
    void execute(PlaceOrderRequest request, OrderOutputBoundary output);
}
