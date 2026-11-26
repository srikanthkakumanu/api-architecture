package com.arch.design.ddd_fdd.ordering.shared;

import com.arch.design.ddd_fdd.ordering.domain.Order;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Response shape shared by the feature slices. */
public record OrderResponse(UUID id, String customerId, String status, BigDecimal total, List<Line> lines) {

    public record Line(String productId, int quantity, BigDecimal unitPrice) {}

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.id(),
                order.customerId(),
                order.status().name(),
                order.total().amount(),
                order.lines().stream()
                        .map(l -> new Line(l.productId(), l.quantity(), l.unitPrice().amount()))
                        .toList());
    }
}
