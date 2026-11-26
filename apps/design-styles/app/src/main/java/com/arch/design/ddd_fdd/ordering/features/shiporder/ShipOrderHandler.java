package com.arch.design.ddd_fdd.ordering.features.shiporder;

import com.arch.design.ddd_fdd.ordering.domain.Order;
import com.arch.design.ddd_fdd.ordering.domain.OrderNotFoundException;
import com.arch.design.ddd_fdd.ordering.domain.OrderRepository;
import com.arch.design.ddd_fdd.ordering.shared.OrderResponse;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("bothShipOrderHandler")
class ShipOrderHandler {

    private final OrderRepository orders;

    ShipOrderHandler(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    OrderResponse handle(UUID id) {
        Order order = orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        order.ship();
        return OrderResponse.from(orders.save(order));
    }
}
