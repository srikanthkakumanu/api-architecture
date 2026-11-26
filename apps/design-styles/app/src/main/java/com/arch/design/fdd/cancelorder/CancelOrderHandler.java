package com.arch.design.fdd.cancelorder;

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
class CancelOrderHandler {

    private final FddOrderRepository orders;

    CancelOrderHandler(FddOrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    OrderResponse handle(UUID id) {
        FddOrder order = orders.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));

        if (order.getStatus() == OrderStatus.SHIPPED) {
            throw new BusinessRuleException("A shipped order cannot be cancelled");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessRuleException("Order is already cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(orders.save(order));
    }
}
