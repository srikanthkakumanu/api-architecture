package com.arch.design.cleancode.adapter.persistence;

import com.arch.design.cleancode.entity.Money;
import com.arch.design.cleancode.entity.Order;
import com.arch.design.cleancode.entity.OrderLine;
import com.arch.design.cleancode.usecase.port.OrderGateway;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Interface adapter: implements the use-case gateway with Spring Data JPA. */
@Repository("cleanJpaOrderGateway")
class JpaOrderGateway implements OrderGateway {

    private final CleanOrderJpaRepository jpa;

    JpaOrderGateway(CleanOrderJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        return toEntityModel(jpa.save(toJpa(order)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(UUID id) {
        return jpa.findById(id).map(this::toEntityModel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return jpa.findAll().stream().map(this::toEntityModel).toList();
    }

    private CleanOrderEntity toJpa(Order order) {
        List<CleanOrderLineEntity> lines = order.lines().stream()
                .map(l -> new CleanOrderLineEntity(
                        l.productId(), l.quantity(), l.unitPrice().amount(), l.unitPrice().currency()))
                .toList();
        return new CleanOrderEntity(order.id(), order.customerId(), order.status(), lines);
    }

    private Order toEntityModel(CleanOrderEntity jpaOrder) {
        List<OrderLine> lines = jpaOrder.getLines().stream()
                .map(l -> new OrderLine(
                        l.getProductId(), l.getQuantity(), new Money(l.getUnitPrice(), l.getCurrency())))
                .toList();
        return Order.reconstitute(jpaOrder.getId(), jpaOrder.getCustomerId(), lines, jpaOrder.getStatus());
    }
}
