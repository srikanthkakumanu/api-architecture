package com.arch.design.ddd.api;

import com.arch.design.ddd.application.OrderService;
import com.arch.design.ddd.application.OrderService.LineCommand;
import com.arch.design.ddd.application.OrderService.PlaceOrderCommand;
import com.arch.design.ddd.domain.Order;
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

@RestController
@RequestMapping("/orders")
class OrderController {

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

    private final OrderService service;

    OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderResponse place(@RequestBody PlaceOrderRequest request) {
        List<LineCommand> lines = request.lines().stream()
                .map(l -> new LineCommand(l.productId(), l.quantity(), l.unitPrice()))
                .toList();
        return OrderResponse.from(service.placeOrder(new PlaceOrderCommand(request.customerId(), lines)));
    }

    @GetMapping("/{id}")
    OrderResponse get(@PathVariable UUID id) {
        return OrderResponse.from(service.getOrder(id));
    }

    @PostMapping("/{id}/cancel")
    OrderResponse cancel(@PathVariable UUID id) {
        return OrderResponse.from(service.cancelOrder(id));
    }

    @PostMapping("/{id}/ship")
    OrderResponse ship(@PathVariable UUID id) {
        return OrderResponse.from(service.shipOrder(id));
    }
}
