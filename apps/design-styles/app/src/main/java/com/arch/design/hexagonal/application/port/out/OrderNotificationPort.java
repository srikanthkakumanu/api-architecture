package com.arch.design.hexagonal.application.port.out;

import com.arch.design.hexagonal.domain.Order;

/**
 * Driven (outbound) port for telling the outside world that an order changed.
 * Could be implemented by an email sender, a message broker or a log.
 */
public interface OrderNotificationPort {
    void orderChanged(Order order);
}
