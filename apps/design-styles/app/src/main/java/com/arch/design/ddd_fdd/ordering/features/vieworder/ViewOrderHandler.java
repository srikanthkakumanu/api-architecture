package com.arch.design.ddd_fdd.ordering.features.vieworder;

import com.arch.design.ddd_fdd.ordering.domain.OrderNotFoundException;
import com.arch.design.ddd_fdd.ordering.domain.OrderRepository;
import com.arch.design.ddd_fdd.ordering.shared.OrderResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("bothViewOrderHandler")
class ViewOrderHandler {

    private final OrderRepository orders;

    ViewOrderHandler(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    OrderResponse getById(UUID id) {
        return orders.findById(id)
                .map(OrderResponse::from)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional(readOnly = true)
    List<OrderResponse> getAll() {
        return orders.findAll().stream().map(OrderResponse::from).toList();
    }
}
