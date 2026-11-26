package com.arch.design.fdd.vieworder;

import com.arch.design.fdd.shared.OrderResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fdd/orders")
class ViewOrderController {

    private final ViewOrderHandler handler;

    ViewOrderController(ViewOrderHandler handler) {
        this.handler = handler;
    }

    @GetMapping("/{id}")
    OrderResponse get(@PathVariable UUID id) {
        return handler.getById(id);
    }

    @GetMapping
    List<OrderResponse> list() {
        return handler.getAll();
    }
}
