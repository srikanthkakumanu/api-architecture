package com.arch.design.ddd_fdd.ordering.infra;

import com.arch.design.ddd_fdd.ordering.domain.Money;
import com.arch.design.ddd_fdd.ordering.domain.Order;
import com.arch.design.ddd_fdd.ordering.domain.OrderLine;
import com.arch.design.ddd_fdd.ordering.domain.OrderRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/** Adapter: implements the domain port with Spring Data JPA and maps both ways. */
@Repository("bothOrderRepositoryAdapter")
class BothOrderRepositoryAdapter implements OrderRepository {

    private final BothOrderJpaRepository jpa;

    BothOrderRepositoryAdapter(BothOrderJpaRepository jpa) {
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

    @Override
    public List<Order> findAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    private BothOrderEntity toEntity(Order order) {
        List<BothOrderLineEntity> lines = order.lines().stream()
                .map(l -> new BothOrderLineEntity(
                        l.productId(), l.quantity(), l.unitPrice().amount(), l.unitPrice().currency()))
                .toList();
        return new BothOrderEntity(order.id(), order.customerId(), order.status(), lines);
    }

    private Order toDomain(BothOrderEntity entity) {
        List<OrderLine> lines = entity.getLines().stream()
                .map(l -> OrderLine.restore(
                        l.getProductId(), l.getQuantity(), new Money(l.getUnitPrice(), l.getCurrency())))
                .toList();
        return Order.reconstitute(entity.getId(), entity.getCustomerId(), lines, entity.getStatus());
    }
}
