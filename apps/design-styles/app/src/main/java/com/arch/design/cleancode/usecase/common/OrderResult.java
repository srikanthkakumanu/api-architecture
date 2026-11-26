package com.arch.design.cleancode.usecase.common;

import com.arch.design.cleancode.entity.Order;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Plain output data handed to the output boundary. Contains no entities. */
public record OrderResult(
        UUID id, String customerId, String status, BigDecimal total, String currency, List<LineResult> lines) {

    public record LineResult(String productId, int quantity, BigDecimal unitPrice) {}

    public static OrderResult from(Order order) {
        return new OrderResult(
                order.id(),
                order.customerId(),
                order.status().name(),
                order.total().amount(),
                order.total().currency(),
                order.lines().stream()
                        .map(l -> new LineResult(l.productId(), l.quantity(), l.unitPrice().amount()))
                        .toList());
    }
}
