package com.arch.design.cleancode.usecase.port;

import com.arch.design.cleancode.entity.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Gateway interface owned by the use-case ring. The persistence adapter implements it. */
public interface OrderGateway {
    Order save(Order order);
    Optional<Order> findById(UUID id);
    List<Order> findAll();
}
