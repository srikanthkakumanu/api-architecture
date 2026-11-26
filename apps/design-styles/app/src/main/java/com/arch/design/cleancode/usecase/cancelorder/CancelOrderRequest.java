package com.arch.design.cleancode.usecase.cancelorder;

import java.util.UUID;

public record CancelOrderRequest(UUID orderId) {}
