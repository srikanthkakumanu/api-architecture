package com.arch.design.cleancode.entity;

public class OrderLine {

    private final String productId;
    private final int quantity;
    private final Money unitPrice;

    public OrderLine(String productId, int quantity, Money unitPrice) {
        if (productId == null || productId.isBlank()) {
            throw new BusinessRuleException("Product id is required");
        }
        if (quantity <= 0) {
            throw new BusinessRuleException("Quantity must be positive");
        }
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String productId() { return productId; }
    public int quantity() { return quantity; }
    public Money unitPrice() { return unitPrice; }

    public Money lineTotal() {
        return unitPrice.times(quantity);
    }
}
