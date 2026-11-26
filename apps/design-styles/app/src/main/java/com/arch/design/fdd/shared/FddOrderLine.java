package com.arch.design.fdd.shared;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

/** Plain data holder. Business rules live in each feature's handler. */
@Entity
@Table(name = "fdd_order_lines")
public class FddOrderLine {

    @Id
    private UUID id = UUID.randomUUID();

    private String productId;
    private int quantity;
    private BigDecimal unitPrice;

    protected FddOrderLine() {}

    public FddOrderLine(String productId, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
}
