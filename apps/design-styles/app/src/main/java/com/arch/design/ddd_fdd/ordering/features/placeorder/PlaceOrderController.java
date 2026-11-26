package com.arch.design.ddd_fdd.ordering.features.placeorder;

import com.arch.design.ddd_fdd.ordering.shared.OrderResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController("bothPlaceOrderController")
@RequestMapping("/both/orders")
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
