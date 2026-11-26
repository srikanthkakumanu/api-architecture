package com.arch.design.ddd_fdd.ordering.domain;

/** Entity inside the Order aggregate. Only reachable through Order. */
public class OrderLine {

    private final String productId;
    private final int quantity;
    private final Money unitPrice;

    OrderLine(String productId, int quantity, Money unitPrice) {
        if (productId == null || productId.isBlank()) {
            throw new DomainException("Product id is required");
        }
        if (quantity <= 0) {
            throw new DomainException("Quantity must be positive");
        }
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    /** Used by the persistence adapter to rebuild lines; the constructor stays package-private. */
    public static OrderLine restore(String productId, int quantity, Money unitPrice) {
        return new OrderLine(productId, quantity, unitPrice);
    }

    public String productId() { return productId; }
    public int quantity() { return quantity; }
    public Money unitPrice() { return unitPrice; }

    public Money lineTotal() {
        return unitPrice.times(quantity);
    }
}
