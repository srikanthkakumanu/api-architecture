package com.arch.design.fdd.cancelorder;

import com.arch.design.fdd.shared.OrderResponse;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fdd/orders")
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
