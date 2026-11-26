package com.arch.design.ddd.infra;

import com.arch.design.ddd.domain.Money;
import com.arch.design.ddd.domain.Order;
import com.arch.design.ddd.domain.OrderLine;
import com.arch.design.ddd.domain.OrderRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/** Adapter: implements the domain port using Spring Data JPA and maps  ways. */
@Repository
class JpaOrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository jpa;

    JpaOrderRepositoryAdapter(OrderJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Order save(Order order) {
        return toDomain(jpa.save(toEntity(order)));
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    private OrderEntity toEntity(Order order) {
        List<OrderLineEntity> lines = order.lines().stream()
                .map(l -> new OrderLineEntity(
                        l.productId(), l.quantity(), l.unitPrice().amount(), l.unitPrice().currency()))
                .toList();
        return new OrderEntity(order.id(), order.customerId(), order.status(), lines);
    }

    private Order toDomain(OrderEntity entity) {
        List<OrderLine> lines = entity.getLines().stream()
                .map(l -> OrderLine.restore(
                        l.getProductId(), l.getQuantity(), new Money(l.getUnitPrice(), l.getCurrency())))
                .toList();
        return Order.reconstitute(entity.getId(), entity.getCustomerId(), lines, entity.getStatus());
    }
}
