package com.arch.design.hexagonal.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.arch.design.hexagonal.application.port.in.PlaceOrderUseCase.PlaceOrderCommand;
import com.arch.design.hexagonal.application.port.out.LoadOrderPort;
import com.arch.design.hexagonal.application.port.out.OrderNotificationPort;
import com.arch.design.hexagonal.application.port.out.SaveOrderPort;
import com.arch.design.hexagonal.application.service.OrderService;
import com.arch.design.hexagonal.domain.DomainException;
import com.arch.design.hexagonal.domain.Order;
import com.arch.design.hexagonal.domain.OrderStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The core tested through its ports with in-memory test adapters:
 * no Spring, no database, no web.
 */
class OrderServiceTest {

    static class InMemoryOrderAdapter implements LoadOrderPort, SaveOrderPort {
        final Map<UUID, Order> store = new HashMap<>();

        @Override
        public Order save(Order order) {
            store.put(order.id(), order);
            return order;
        }

        @Override
        public Optional<Order> loadById(UUID id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<Order> loadAll() {
            return new ArrayList<>(store.values());
        }
    }

    static class RecordingNotificationAdapter implements OrderNotificationPort {
        final List<OrderStatus> events = new ArrayList<>();

        @Override
        public void orderChanged(Order order) {
            events.add(order.status());
        }
    }

    InMemoryOrderAdapter storage;
    RecordingNotificationAdapter notifications;
    OrderService service;

    @BeforeEach
    void setUp() {
        storage = new InMemoryOrderAdapter();
        notifications = new RecordingNotificationAdapter();
        service = new OrderService(storage, storage, notifications);
    }

    private Order place() {
        return service.placeOrder(new PlaceOrderCommand("c-1", List.of(
                new PlaceOrderCommand.Line("p-1", 2, new BigDecimal("10.00")),
                new PlaceOrderCommand.Line("p-2", 1, new BigDecimal("5.50")))));
    }

    @Test
    void placeOrderSavesAndNotifies() {
        Order order = place();

        assertEquals(OrderStatus.PLACED, order.status());
        assertEquals(new BigDecimal("25.50"), order.total().amount());
        assertEquals(1, storage.store.size());
        assertEquals(List.of(OrderStatus.PLACED), notifications.events);
    }

    @Test
    void shipThenCancelIsRejectedAndNotNotified() {
        Order order = place();
        service.shipOrder(order.id());

        assertThrows(DomainException.class, () -> service.cancelOrder(order.id()));
        assertEquals(List.of(OrderStatus.PLACED, OrderStatus.SHIPPED), notifications.events);
    }

    @Test
    void unknownOrderIsNotFound() {
        assertThrows(OrderNotFoundException.class, () -> service.getOrder(UUID.randomUUID()));
    }

    @Test
    void listReturnsAllOrders() {
        place();
        place();

        assertEquals(2, service.listOrders().size());
    }
}
