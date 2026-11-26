package com.arch.design.hexagonal.application.port.in;

import com.arch.design.hexagonal.domain.Order;
import java.util.UUID;

public interface GetOrderQuery {
    Order getOrder(UUID orderId);
}
