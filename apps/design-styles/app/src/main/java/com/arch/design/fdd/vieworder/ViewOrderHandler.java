package com.arch.design.fdd.vieworder;

import com.arch.design.fdd.shared.FddOrderRepository;
import com.arch.design.fdd.shared.OrderResponse;
import com.arch.design.fdd.shared.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ViewOrderHandler {

    private final FddOrderRepository orders;

    ViewOrderHandler(FddOrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    OrderResponse getById(UUID id) {
        return orders.findById(id)
                .map(OrderResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(id));
    }

    @Transactional(readOnly = true)
    List<OrderResponse> getAll() {
        return orders.findAll().stream().map(OrderResponse::from).toList();
    }
}
