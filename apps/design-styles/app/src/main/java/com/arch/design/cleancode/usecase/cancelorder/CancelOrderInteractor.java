package com.arch.design.cleancode.usecase.cancelorder;

import com.arch.design.cleancode.entity.Order;
import com.arch.design.cleancode.usecase.common.OrderNotFoundException;
import com.arch.design.cleancode.usecase.common.OrderOutputBoundary;
import com.arch.design.cleancode.usecase.common.OrderResult;
import com.arch.design.cleancode.usecase.port.OrderGateway;

public class CancelOrderInteractor implements CancelOrderInputBoundary {

    private final OrderGateway gateway;

    public CancelOrderInteractor(OrderGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void execute(CancelOrderRequest request, OrderOutputBoundary output) {
        Order order = gateway.findById(request.orderId())
                .orElseThrow(() -> new OrderNotFoundException(request.orderId()));
        order.cancel();
        output.present(OrderResult.from(gateway.save(order)));
    }
}
