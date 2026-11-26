package com.arch.design.cleancode.usecase.shiporder;

import com.arch.design.cleancode.entity.Order;
import com.arch.design.cleancode.usecase.common.OrderNotFoundException;
import com.arch.design.cleancode.usecase.common.OrderOutputBoundary;
import com.arch.design.cleancode.usecase.common.OrderResult;
import com.arch.design.cleancode.usecase.port.OrderGateway;

public class ShipOrderInteractor implements ShipOrderInputBoundary {

    private final OrderGateway gateway;

    public ShipOrderInteractor(OrderGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void execute(ShipOrderRequest request, OrderOutputBoundary output) {
        Order order = gateway.findById(request.orderId())
                .orElseThrow(() -> new OrderNotFoundException(request.orderId()));
        order.ship();
        output.present(OrderResult.from(gateway.save(order)));
    }
}
