package com.arch.design.cleancode.adapter.web;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** What the client sees. Formatted by the presenter, not by the use case. */
public record OrderViewModel(UUID id, String customerId, String status, String total, List<LineViewModel> lines) {

    public record LineViewModel(String productId, int quantity, BigDecimal unitPrice) {}
}
