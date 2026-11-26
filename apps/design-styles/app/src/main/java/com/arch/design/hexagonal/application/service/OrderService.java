package com.arch.design.hexagonal.application.service;

import com.arch.design.hexagonal.application.OrderNotFoundException;
import com.arch.design.hexagonal.application.port.in.CancelOrderUseCase;
import com.arch.design.hexagonal.application.port.in.GetOrderQuery;
import com.arch.design.hexagonal.application.port.in.ListOrdersQuery;
import com.arch.design.hexagonal.application.port.in.PlaceOrderUseCase;
import com.arch.design.hexagonal.application.port.in.ShipOrderUseCase;
import com.arch.design.hexagonal.application.port.out.LoadOrderPort;
import com.arch.design.hexagonal.application.port.out.OrderNotificationPort;
import com.arch.design.hexagonal.application.port.out.SaveOrderPort;
import com.arch.design.hexagonal.domain.Money;
import com.arch.design.hexagonal.domain.Order;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The inside of the hexagon. Implements every driving port and uses only driven ports,
 * so it never touches HTTP, JPA or any other technology.
 */
@Service("hexagonalOrderService")
public class OrderService
        implements PlaceOrderUseCase, CancelOrderUseCase, ShipOrderUseCase, GetOrderQuery, ListOrdersQuery {

    private final LoadOrderPort loadOrder;
    private final SaveOrderPort saveOrder;
    private final OrderNotificationPort notifications;

    public OrderService(LoadOrderPort loadOrder, SaveOrderPort saveOrder, OrderNotificationPort notifications) {
        this.loadOrder = loadOrder;
        this.saveOrder = saveOrder;
        this.notifications = notifications;
    }

    @Override
    @Transactional
    public Order placeOrder(PlaceOrderCommand command) {
        Order order = Order.draft(command.customerId());
        for (PlaceOrderCommand.Line line : command.lines()) {
            order.addLine(line.productId(), line.quantity(), new Money(line.unitPrice(), "USD"));
        }
        order.place();
        return saveAndNotify(order);
    }

    @Override
    @Transactional
    public Order cancelOrder(UUID orderId) {
        Order order = load(orderId);
        order.cancel();
        return saveAndNotify(order);
    }

    @Override
    @Transactional
    public Order shipOrder(UUID orderId) {
        Order order = load(orderId);
        order.ship();
        return saveAndNotify(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrder(UUID orderId) {
        return load(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> listOrders() {
        return loadOrder.loadAll();
    }

    private Order load(UUID id) {
        return loadOrder.loadById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    private Order saveAndNotify(Order order) {
        Order saved = saveOrder.save(order);
        notifications.orderChanged(saved);
        return saved;
    }
}
