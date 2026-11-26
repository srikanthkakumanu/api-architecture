package com.arch.design.ddd_fdd.ordering.features.placeorder;

import java.math.BigDecimal;
import java.util.List;

public record PlaceOrderRequest(String customerId, List<Item> lines) {

    public record Item(String productId, int quantity, BigDecimal unitPrice) {}
}
