package com.arch.design.hexagonal.application.port.out;

import com.arch.design.hexagonal.domain.Order;

/** Driven (outbound) port: the core needs to store orders, but not how. */
public interface SaveOrderPort {
    Order save(Order order);
}
