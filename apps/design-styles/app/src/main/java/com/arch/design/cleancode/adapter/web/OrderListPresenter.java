package com.arch.design.cleancode.adapter.web;

import com.arch.design.cleancode.usecase.common.OrderListOutputBoundary;
import com.arch.design.cleancode.usecase.common.OrderResult;
import java.util.List;

class OrderListPresenter implements OrderListOutputBoundary {

    private List<OrderViewModel> viewModels = List.of();

    @Override
    public void present(List<OrderResult> results) {
        this.viewModels = results.stream().map(OrderPresenter::toViewModel).toList();
    }

    List<OrderViewModel> viewModels() {
        return viewModels;
    }
}
