package com.arch.design.cleancode.adapter.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "clean_order_lines")
public class CleanOrderLineEntity {

    @Id
    private UUID id = UUID.randomUUID();

    private String productId;
    private int quantity;
    private BigDecimal unitPrice;
    private String currency;

    protected CleanOrderLineEntity() {}

    public CleanOrderLineEntity(String productId, int quantity, BigDecimal unitPrice, String currency) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.currency = currency;
    }

    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getCurrency() { return currency; }
}
