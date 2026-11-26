package com.arch.design.ddd.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pure unit tests: no Spring context, no database. */
class OrderTest {

    @Test
    @DisplayName("total is the sum of line totals")
    void totalSumsLines() {
        Order order = Order.draft("c-1");
        order.addLine("p-1", 2, Money.usd("10.00"));
        order.addLine("p-2", 1, Money.usd("5.50"));

        assertEquals(Money.usd("25.50"), order.total());
    }

    @Test
    @DisplayName("cannot place an empty order")
    void cannotPlaceEmpty() {
        Order order = Order.draft("c-1");
        assertThrows(DomainException.class, order::place);
    }

    @Test
    @DisplayName("cannot add lines after the order is placed")
    void cannotAddAfterPlaced() {
        Order order = Order.draft("c-1");
        order.addLine("p-1", 1, Money.usd("1.00"));
        order.place();

        assertThrows(DomainException.class, () -> order.addLine("p-2", 1, Money.usd("1.00")));
    }

    @Test
    @DisplayName("shipped order cannot be cancelled")
    void cannotCancelShipped() {
        Order order = Order.draft("c-1");
        order.addLine("p-1", 1, Money.usd("1.00"));
        order.place();
        order.ship();

        assertThrows(DomainException.class, order::cancel);
        assertEquals(OrderStatus.SHIPPED, order.status());
    }

    @Test
    @DisplayName("quantity must be positive")
    void quantityMustBePositive() {
        Order order = Order.draft("c-1");
        assertThrows(DomainException.class, () -> order.addLine("p-1", 0, Money.usd("1.00")));
    }

    @Test
    @DisplayName("cannot exceed the maximum number of lines")
    void cannotExceedMaxLines() {
        Order order = Order.draft("c-1");
        for (int i = 0; i < Order.MAX_LINES; i++) {
            order.addLine("p-" + i, 1, Money.usd("1.00"));
        }
        assertThrows(DomainException.class, () -> order.addLine("extra", 1, Money.usd("1.00")));
    }
}
