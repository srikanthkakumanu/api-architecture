package com.arch.design.hexagonal.application.port.out;

import com.arch.design.hexagonal.domain.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Driven (outbound) port: the core needs to read orders, but not from where. */
public interface LoadOrderPort {
    Optional<Order> loadById(UUID id);
    List<Order> loadAll();
}
