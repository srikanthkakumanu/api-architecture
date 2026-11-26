package com.arch.design.ddd_fdd.ordering.features.cancelorder;

import com.arch.design.ddd_fdd.ordering.shared.OrderResponse;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("bothCancelOrderController")
@RequestMapping("/both/orders")
class CancelOrderController {

    private final CancelOrderHandler handler;

    CancelOrderController(CancelOrderHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{id}/cancel")
    OrderResponse cancel(@PathVariable UUID id) {
        return handler.handle(id);
    }
}
