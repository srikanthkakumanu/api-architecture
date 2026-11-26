package com.arch.design.ddd.application;

import com.arch.design.ddd.domain.Money;
import com.arch.design.ddd.domain.Order;
import com.arch.design.ddd.domain.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Application service: orchestrates use cases, holds no business rules. */
@Service
public class OrderService {

    public record LineCommand(String productId, int quantity, BigDecimal unitPrice) {}

    public record PlaceOrderCommand(String customerId, List<LineCommand> lines) {}

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    public Order placeOrder(PlaceOrderCommand command) {
        Order order = Order.draft(command.customerId());
        for (LineCommand line : command.lines()) {
            order.addLine(line.productId(), line.quantity(), new Money(line.unitPrice(), "USD"));
        }
        order.place();
        return orders.save(order);
    }

    @Transactional
    public Order cancelOrder(UUID id) {
        Order order = load(id);
        order.cancel();
        return orders.save(order);
    }

    @Transactional
    public Order shipOrder(UUID id) {
        Order order = load(id);
        order.ship();
        return orders.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrder(UUID id) {
        return load(id);
    }

    private Order load(UUID id) {
        return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
