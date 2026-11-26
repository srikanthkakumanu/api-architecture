package com.arch.design.fdd.shiporder;

import com.arch.design.fdd.shared.BusinessRuleException;
import com.arch.design.fdd.shared.FddOrder;
import com.arch.design.fdd.shared.FddOrderRepository;
import com.arch.design.fdd.shared.OrderResponse;
import com.arch.design.fdd.shared.OrderStatus;
import com.arch.design.fdd.shared.ResourceNotFoundException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ShipOrderHandler {

    private final FddOrderRepository orders;

    ShipOrderHandler(FddOrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    OrderResponse handle(UUID id) {
        FddOrder order = orders.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BusinessRuleException("Only a placed order can be shipped");
        }

        order.setStatus(OrderStatus.SHIPPED);
        return OrderResponse.from(orders.save(order));
    }
}
