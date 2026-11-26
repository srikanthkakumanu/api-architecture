package com.arch.design.ddd_fdd.ordering.features.vieworder;

import com.arch.design.ddd_fdd.ordering.shared.OrderResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("bothViewOrderController")
@RequestMapping("/both/orders")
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
