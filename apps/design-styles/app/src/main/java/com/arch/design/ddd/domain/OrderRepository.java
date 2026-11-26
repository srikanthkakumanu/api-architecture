package com.arch.design.ddd.domain;

import java.util.Optional;
import java.util.UUID;

/** Port owned by the domain. Implemented in infra. */
public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(UUID id);
}
