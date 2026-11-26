package com.arch.design.cleancode.usecase.placeorder;

import com.arch.design.cleancode.entity.Money;
import com.arch.design.cleancode.entity.Order;
import com.arch.design.cleancode.usecase.common.OrderOutputBoundary;
import com.arch.design.cleancode.usecase.common.OrderResult;
import com.arch.design.cleancode.usecase.port.OrderGateway;

/** Plain Java: no Spring annotations, so it can be tested without a framework. */
public class PlaceOrderInteractor implements PlaceOrderInputBoundary {

    private final OrderGateway gateway;

    public PlaceOrderInteractor(OrderGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void execute(PlaceOrderRequest request, OrderOutputBoundary output) {
        Order order = Order.draft(request.customerId());
        for (PlaceOrderRequest.Item item : request.lines()) {
            order.addLine(item.productId(), item.quantity(), new Money(item.unitPrice(), "USD"));
        }
        order.place();
        output.present(OrderResult.from(gateway.save(order)));
    }
}
