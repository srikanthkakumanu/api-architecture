package com.arch.design.cleancode.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.arch.design.cleancode.entity.BusinessRuleException;
import com.arch.design.cleancode.entity.Order;
import com.arch.design.cleancode.usecase.cancelorder.CancelOrderInteractor;
import com.arch.design.cleancode.usecase.cancelorder.CancelOrderRequest;
import com.arch.design.cleancode.usecase.common.OrderNotFoundException;
import com.arch.design.cleancode.usecase.common.OrderResult;
import com.arch.design.cleancode.usecase.placeorder.PlaceOrderInteractor;
import com.arch.design.cleancode.usecase.placeorder.PlaceOrderRequest;
import com.arch.design.cleancode.usecase.port.OrderGateway;
import com.arch.design.cleancode.usecase.shiporder.ShipOrderInteractor;
import com.arch.design.cleancode.usecase.shiporder.ShipOrderRequest;
import com.arch.design.cleancode.usecase.vieworder.ViewOrderInteractor;
import com.arch.design.cleancode.usecase.vieworder.ViewOrderRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Use-case ring tested with an in-memory gateway: no Spring, no database, no web. */
class InteractorTest {

    static class InMemoryOrderGateway implements OrderGateway {
        private final Map<UUID, Order> store = new HashMap<>();

        @Override
        public Order save(Order order) {
            store.put(order.id(), order);
            return order;
        }

        @Override
        public Optional<Order> findById(UUID id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<Order> findAll() {
            return new ArrayList<>(store.values());
        }
    }

    InMemoryOrderGateway gateway;
    AtomicReference<OrderResult> captured;

    @BeforeEach
    void setUp() {
        gateway = new InMemoryOrderGateway();
        captured = new AtomicReference<>();
    }

    private OrderResult place() {
        new PlaceOrderInteractor(gateway).execute(
                new PlaceOrderRequest("c-1", List.of(
                        new PlaceOrderRequest.Item("p-1", 2, new BigDecimal("10.00")),
                        new PlaceOrderRequest.Item("p-2", 1, new BigDecimal("5.50")))),
                captured::set);
        return captured.get();
    }

    @Test
    void placeOrderSavesAndPresentsResult() {
        OrderResult result = place();

        assertEquals("PLACED", result.status());
        assertEquals(new BigDecimal("25.50"), result.total());
        assertEquals(1, gateway.findAll().size());
    }

    @Test
    void placeOrderWithoutLinesFailsWithBusinessRule() {
        PlaceOrderInteractor interactor = new PlaceOrderInteractor(gateway);

        assertThrows(BusinessRuleException.class,
                () -> interactor.execute(new PlaceOrderRequest("c-1", List.of()), captured::set));
    }

    @Test
    void shippedOrderCannotBeCancelled() {
        UUID id = place().id();
        new ShipOrderInteractor(gateway).execute(new ShipOrderRequest(id), captured::set);

        assertEquals("SHIPPED", captured.get().status());
        assertThrows(BusinessRuleException.class,
                () -> new CancelOrderInteractor(gateway).execute(new CancelOrderRequest(id), captured::set));
    }

    @Test
    void viewUnknownOrderFailsWithNotFound() {
        assertThrows(OrderNotFoundException.class,
                () -> new ViewOrderInteractor(gateway).execute(new ViewOrderRequest(UUID.randomUUID()), captured::set));
    }
}
