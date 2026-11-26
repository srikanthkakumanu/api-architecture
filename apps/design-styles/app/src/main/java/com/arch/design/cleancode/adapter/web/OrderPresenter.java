package com.arch.design.cleancode.adapter.web;

import com.arch.design.cleancode.usecase.common.OrderOutputBoundary;
import com.arch.design.cleancode.usecase.common.OrderResult;

/** Output boundary implementation. One instance per request, so it can hold the result. */
class OrderPresenter implements OrderOutputBoundary {

    private OrderViewModel viewModel;

    @Override
    public void present(OrderResult result) {
        this.viewModel = toViewModel(result);
    }

    OrderViewModel viewModel() {
        return viewModel;
    }

    static OrderViewModel toViewModel(OrderResult r) {
        return new OrderViewModel(
                r.id(),
                r.customerId(),
                r.status(),
                r.total().toPlainString() + " " + r.currency(),
                r.lines().stream()
                        .map(l -> new OrderViewModel.LineViewModel(l.productId(), l.quantity(), l.unitPrice()))
                        .toList());
    }
}
