package com.arch.design.fdd.shiporder;

import com.arch.design.fdd.shared.OrderResponse;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fdd/orders")
class ShipOrderController {

    private final ShipOrderHandler handler;

    ShipOrderController(ShipOrderHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{id}/ship")
    OrderResponse ship(@PathVariable UUID id) {
        return handler.handle(id);
    }
}
