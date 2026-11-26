package com.arch.design.ddd_fdd.ordering.features.placeorder;

import com.arch.design.ddd_fdd.ordering.domain.Money;
import com.arch.design.ddd_fdd.ordering.domain.Order;
import com.arch.design.ddd_fdd.ordering.domain.OrderRepository;
import com.arch.design.ddd_fdd.ordering.shared.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The feature slice orchestrates the use case; the rules are enforced
 * by the Order aggregate, not here.
 */
@Service("bothPlaceOrderHandler")
class PlaceOrderHandler {

    private final OrderRepository orders;

    PlaceOrderHandler(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    OrderResponse handle(PlaceOrderRequest request) {
        Order order = Order.draft(request.customerId());
        for (PlaceOrderRequest.Item item : request.lines()) {
            order.addLine(item.productId(), item.quantity(), new Money(item.unitPrice(), "USD"));
        }
        order.place();
        return OrderResponse.from(orders.save(order));
    }
}
