package com.arch.design.ddd_fdd.ordering.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Port owned by the domain. Implemented in infra, used directly by the feature handlers. */
public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(UUID id);
    List<Order> findAll();
}
