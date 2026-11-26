package com.arch.design.cleancode.usecase.vieworder;

import com.arch.design.cleancode.usecase.common.OrderNotFoundException;
import com.arch.design.cleancode.usecase.common.OrderOutputBoundary;
import com.arch.design.cleancode.usecase.common.OrderResult;
import com.arch.design.cleancode.usecase.port.OrderGateway;

public class ViewOrderInteractor implements ViewOrderInputBoundary {

    private final OrderGateway gateway;

    public ViewOrderInteractor(OrderGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void execute(ViewOrderRequest request, OrderOutputBoundary output) {
        output.present(gateway.findById(request.orderId())
                .map(OrderResult::from)
                .orElseThrow(() -> new OrderNotFoundException(request.orderId())));
    }
}
