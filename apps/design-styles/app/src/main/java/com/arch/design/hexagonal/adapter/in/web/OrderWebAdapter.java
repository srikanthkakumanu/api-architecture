package com.arch.design.hexagonal.adapter.in.web;

import com.arch.design.hexagonal.application.port.in.CancelOrderUseCase;
import com.arch.design.hexagonal.application.port.in.GetOrderQuery;
import com.arch.design.hexagonal.application.port.in.ListOrdersQuery;
import com.arch.design.hexagonal.application.port.in.PlaceOrderUseCase;
import com.arch.design.hexagonal.application.port.in.PlaceOrderUseCase.PlaceOrderCommand;
import com.arch.design.hexagonal.application.port.in.ShipOrderUseCase;
import com.arch.design.hexagonal.domain.Order;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Driving adapter: translates HTTP into calls on the inbound ports. */
@RestController("hexagonalOrderWebAdapter")
@RequestMapping("/hex/orders")
class OrderWebAdapter {

    record LineRequest(String productId, int quantity, BigDecimal unitPrice) {}

    record PlaceOrderRequest(String customerId, List<LineRequest> lines) {}

    record LineResponse(String productId, int quantity, BigDecimal unitPrice) {}

    record OrderResponse(UUID id, String customerId, String status, BigDecimal total, List<LineResponse> lines) {
        static OrderResponse from(Order o) {
            return new OrderResponse(
                    o.id(),
                    o.customerId(),
                    o.status().name(),
                    o.total().amount(),
                    o.lines().stream()
                            .map(l -> new LineResponse(l.productId(), l.quantity(), l.unitPrice().amount()))
                            .toList());
        }
    }

    private final PlaceOrderUseCase placeOrder;
    private final CancelOrderUseCase cancelOrder;
    private final ShipOrderUseCase shipOrder;
    private final GetOrderQuery getOrder;
    private final ListOrdersQuery listOrders;

    OrderWebAdapter(
            PlaceOrderUseCase placeOrder,
            CancelOrderUseCase cancelOrder,
            ShipOrderUseCase shipOrder,
            GetOrderQuery getOrder,
            ListOrdersQuery listOrders) {
        this.placeOrder = placeOrder;
        this.cancelOrder = cancelOrder;
        this.shipOrder = shipOrder;
        this.getOrder = getOrder;
        this.listOrders = listOrders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderResponse place(@RequestBody PlaceOrderRequest request) {
        List<LineRequest> lines = request.lines() == null ? List.of() : request.lines();
        PlaceOrderCommand command = new PlaceOrderCommand(
                request.customerId(),
                lines.stream()
                        .map(l -> new PlaceOrderCommand.Line(l.productId(), l.quantity(), l.unitPrice()))
                        .toList());
        return OrderResponse.from(placeOrder.placeOrder(command));
    }

    @GetMapping("/{id}")
    OrderResponse get(@PathVariable UUID id) {
        return OrderResponse.from(getOrder.getOrder(id));
    }

    @GetMapping
    List<OrderResponse> list() {
        return listOrders.listOrders().stream().map(OrderResponse::from).toList();
    }

    @PostMapping("/{id}/cancel")
    OrderResponse cancel(@PathVariable UUID id) {
        return OrderResponse.from(cancelOrder.cancelOrder(id));
    }

    @PostMapping("/{id}/ship")
    OrderResponse ship(@PathVariable UUID id) {
        return OrderResponse.from(shipOrder.shipOrder(id));
    }
}
