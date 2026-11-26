package com.arch.design.hexagonal.application.port.in;

import com.arch.design.hexagonal.domain.Order;
import java.util.List;

public interface ListOrdersQuery {
    List<Order> listOrders();
}
