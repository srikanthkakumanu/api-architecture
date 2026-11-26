package com.arch.design.fdd.placeorder;

import com.arch.design.fdd.shared.OrderResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fdd/orders")
class PlaceOrderController {

    private final PlaceOrderHandler handler;

    PlaceOrderController(PlaceOrderHandler handler) {
        this.handler = handler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderResponse place(@RequestBody PlaceOrderRequest request) {
        return handler.handle(request);
    }
}
