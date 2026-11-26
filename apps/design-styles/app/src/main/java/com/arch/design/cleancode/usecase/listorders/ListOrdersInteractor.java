package com.arch.design.cleancode.usecase.listorders;

import com.arch.design.cleancode.usecase.common.OrderListOutputBoundary;
import com.arch.design.cleancode.usecase.common.OrderResult;
import com.arch.design.cleancode.usecase.port.OrderGateway;

public class ListOrdersInteractor implements ListOrdersInputBoundary {

    private final OrderGateway gateway;

    public ListOrdersInteractor(OrderGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void execute(OrderListOutputBoundary output) {
        output.present(gateway.findAll().stream().map(OrderResult::from).toList());
    }
}
