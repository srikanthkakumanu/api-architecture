package com.arch.design.cleancode.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Enterprise business rules. Depends on nothing outside this package. */
public class Order {

    public static final int MAX_LINES = 20;

    private final UUID id;
    private final String customerId;
    private final List<OrderLine> lines;
    private OrderStatus status;

    private Order(UUID id, String customerId, List<OrderLine> lines, OrderStatus status) {
        this.id = id;
        this.customerId = customerId;
        this.lines = lines;
        this.status = status;
    }

    public static Order draft(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new BusinessRuleException("Customer id is required");
        }
        return new Order(UUID.randomUUID(), customerId, new ArrayList<>(), OrderStatus.DRAFT);
    }

    /** Rebuilds an order that already exists in storage. */
    public static Order reconstitute(UUID id, String customerId, List<OrderLine> lines, OrderStatus status) {
        return new Order(id, customerId, new ArrayList<>(lines), status);
    }

    public void addLine(String productId, int quantity, Money unitPrice) {
        requireStatus(OrderStatus.DRAFT, "Lines can only be added to a draft order");
        if (lines.size() >= MAX_LINES) {
            throw new BusinessRuleException("An order cannot have more than " + MAX_LINES + " lines");
        }
        lines.add(new OrderLine(productId, quantity, unitPrice));
    }

    public void place() {
        requireStatus(OrderStatus.DRAFT, "Only a draft order can be placed");
        if (lines.isEmpty()) {
            throw new BusinessRuleException("Cannot place an empty order");
        }
        status = OrderStatus.PLACED;
    }

    public void ship() {
        requireStatus(OrderStatus.PLACED, "Only a placed order can be shipped");
        status = OrderStatus.SHIPPED;
    }

    public void cancel() {
        if (status == OrderStatus.SHIPPED) {
            throw new BusinessRuleException("A shipped order cannot be cancelled");
        }
        if (status == OrderStatus.CANCELLED) {
            throw new BusinessRuleException("Order is already cancelled");
        }
        status = OrderStatus.CANCELLED;
    }

    public Money total() {
        String currency = lines.isEmpty() ? "USD" : lines.get(0).unitPrice().currency();
        return lines.stream().map(OrderLine::lineTotal).reduce(Money.zero(currency), Money::plus);
    }

    private void requireStatus(OrderStatus expected, String message) {
        if (status != expected) {
            throw new BusinessRuleException(message);
        }
    }

    public UUID id() { return id; }
    public String customerId() { return customerId; }
    public OrderStatus status() { return status; }
    public List<OrderLine> lines() { return Collections.unmodifiableList(lines); }
}
