package com.arch.design.ddd_fdd.ordering.features.shiporder;

import com.arch.design.ddd_fdd.ordering.shared.OrderResponse;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("bothShipOrderController")
@RequestMapping("/both/orders")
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
