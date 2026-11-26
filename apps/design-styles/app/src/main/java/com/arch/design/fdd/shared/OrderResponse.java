package com.arch.design.fdd.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

/** Response shape shared by every feature that returns an order. */
public record OrderResponse(UUID id, String customerId, String status, BigDecimal total, List<Line> lines) {

    public record Line(String productId, int quantity, BigDecimal unitPrice) {}

    public static OrderResponse from(FddOrder order) {
        List<Line> lines = order.getLines().stream()
                .map(l -> new Line(l.getProductId(), l.getQuantity(), l.getUnitPrice()))
                .toList();
        BigDecimal total = order.getLines().stream()
                .map(l -> l.getUnitPrice().multiply(BigDecimal.valueOf(l.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getStatus().name(), total, lines);
    }
}
