package com.arch.design.fdd.placeorder;

import com.arch.design.fdd.shared.BusinessRuleException;
import com.arch.design.fdd.shared.FddOrder;
import com.arch.design.fdd.shared.FddOrderLine;
import com.arch.design.fdd.shared.FddOrderRepository;
import com.arch.design.fdd.shared.OrderResponse;
import com.arch.design.fdd.shared.OrderStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Everything for "place an order": validation, rules and persistence in one place. */
@Service
class PlaceOrderHandler {

    private static final int MAX_LINES = 20;

    private final FddOrderRepository orders;

    PlaceOrderHandler(FddOrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    OrderResponse handle(PlaceOrderRequest request) {
        validate(request);

        List<FddOrderLine> lines = request.lines().stream()
                .map(i -> new FddOrderLine(i.productId(), i.quantity(), i.unitPrice()))
                .toList();

        FddOrder order = new FddOrder(UUID.randomUUID(), request.customerId(), OrderStatus.PLACED, lines);
        return OrderResponse.from(orders.save(order));
    }

    private void validate(PlaceOrderRequest request) {
        if (request.customerId() == null || request.customerId().isBlank()) {
            throw new BusinessRuleException("Customer id is required");
        }
        if (request.lines() == null || request.lines().isEmpty()) {
            throw new BusinessRuleException("Cannot place an empty order");
        }
        if (request.lines().size() > MAX_LINES) {
            throw new BusinessRuleException("An order cannot have more than " + MAX_LINES + " lines");
        }
        for (PlaceOrderRequest.Item item : request.lines()) {
            if (item.productId() == null || item.productId().isBlank()) {
                throw new BusinessRuleException("Product id is required");
            }
            if (item.quantity() <= 0) {
                throw new BusinessRuleException("Quantity must be positive");
            }
            if (item.unitPrice() == null || item.unitPrice().signum() < 0) {
                throw new BusinessRuleException("Unit price must be zero or positive");
            }
        }
    }
}
