package com.arch.design.hexagonal.adapter.out.persistence;

import com.arch.design.hexagonal.application.port.out.LoadOrderPort;
import com.arch.design.hexagonal.application.port.out.SaveOrderPort;
import com.arch.design.hexagonal.domain.Money;
import com.arch.design.hexagonal.domain.Order;
import com.arch.design.hexagonal.domain.OrderLine;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Driven adapter: plugs a JPA database into the load and save ports. */
@Component("hexagonalOrderPersistenceAdapter")
class OrderPersistenceAdapter implements LoadOrderPort, SaveOrderPort {

    private final HexOrderJpaRepository jpa;

    OrderPersistenceAdapter(HexOrderJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Order save(Order order) {
        return toDomain(jpa.save(toEntity(order)));
    }

    @Override
    public Optional<Order> loadById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<Order> loadAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    private HexOrderEntity toEntity(Order order) {
        List<HexOrderLineEntity> lines = order.lines().stream()
                .map(l -> new HexOrderLineEntity(
                        l.productId(), l.quantity(), l.unitPrice().amount(), l.unitPrice().currency()))
                .toList();
        return new HexOrderEntity(order.id(), order.customerId(), order.status(), lines);
    }

    private Order toDomain(HexOrderEntity entity) {
        List<OrderLine> lines = entity.getLines().stream()
                .map(l -> new OrderLine(
                        l.getProductId(), l.getQuantity(), new Money(l.getUnitPrice(), l.getCurrency())))
                .toList();
        return Order.reconstitute(entity.getId(), entity.getCustomerId(), lines, entity.getStatus());
    }
}
