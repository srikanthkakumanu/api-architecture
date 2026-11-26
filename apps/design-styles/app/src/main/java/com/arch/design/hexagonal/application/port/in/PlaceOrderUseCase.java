package com.arch.design.hexagonal.application.port.in;

import com.arch.design.hexagonal.domain.Order;
import java.math.BigDecimal;
import java.util.List;

/** Driving (inbound) port: how the outside world asks the core to place an order. */
public interface PlaceOrderUseCase {

    Order placeOrder(PlaceOrderCommand command);

    record PlaceOrderCommand(String customerId, List<Line> lines) {
        public record Line(String productId, int quantity, BigDecimal unitPrice) {}
    }
}
