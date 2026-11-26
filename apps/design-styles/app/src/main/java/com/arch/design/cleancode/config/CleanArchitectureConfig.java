package com.arch.design.cleancode.config;

import com.arch.design.cleancode.usecase.cancelorder.CancelOrderInputBoundary;
import com.arch.design.cleancode.usecase.cancelorder.CancelOrderInteractor;
import com.arch.design.cleancode.usecase.listorders.ListOrdersInputBoundary;
import com.arch.design.cleancode.usecase.listorders.ListOrdersInteractor;
import com.arch.design.cleancode.usecase.placeorder.PlaceOrderInputBoundary;
import com.arch.design.cleancode.usecase.placeorder.PlaceOrderInteractor;
import com.arch.design.cleancode.usecase.port.OrderGateway;
import com.arch.design.cleancode.usecase.shiporder.ShipOrderInputBoundary;
import com.arch.design.cleancode.usecase.shiporder.ShipOrderInteractor;
import com.arch.design.cleancode.usecase.vieworder.ViewOrderInputBoundary;
import com.arch.design.cleancode.usecase.vieworder.ViewOrderInteractor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Outermost ring: the only place that wires interactors to gateways.
 * The interactors themselves carry no Spring annotations.
 */
@Configuration("cleanArchitectureConfig")
class CleanArchitectureConfig {

    @Bean
    PlaceOrderInputBoundary cleanPlaceOrderUseCase(OrderGateway gateway) {
        return new PlaceOrderInteractor(gateway);
    }

    @Bean
    CancelOrderInputBoundary cleanCancelOrderUseCase(OrderGateway gateway) {
        return new CancelOrderInteractor(gateway);
    }

    @Bean
    ShipOrderInputBoundary cleanShipOrderUseCase(OrderGateway gateway) {
        return new ShipOrderInteractor(gateway);
    }

    @Bean
    ViewOrderInputBoundary cleanViewOrderUseCase(OrderGateway gateway) {
        return new ViewOrderInteractor(gateway);
    }

    @Bean
    ListOrdersInputBoundary cleanListOrdersUseCase(OrderGateway gateway) {
        return new ListOrdersInteractor(gateway);
    }
}
