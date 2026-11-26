package com.arch.design.cleancode.adapter.web;

import com.arch.design.cleancode.usecase.cancelorder.CancelOrderInputBoundary;
import com.arch.design.cleancode.usecase.cancelorder.CancelOrderRequest;
import com.arch.design.cleancode.usecase.listorders.ListOrdersInputBoundary;
import com.arch.design.cleancode.usecase.placeorder.PlaceOrderInputBoundary;
import com.arch.design.cleancode.usecase.placeorder.PlaceOrderRequest;
import com.arch.design.cleancode.usecase.shiporder.ShipOrderInputBoundary;
import com.arch.design.cleancode.usecase.shiporder.ShipOrderRequest;
import com.arch.design.cleancode.usecase.vieworder.ViewOrderInputBoundary;
import com.arch.design.cleancode.usecase.vieworder.ViewOrderRequest;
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

/** Interface adapter: converts HTTP to use-case requests and presenter output to HTTP. */
@RestController("cleanOrderController")
@RequestMapping("/clean/orders")
class CleanOrderController {

    record LineBody(String productId, int quantity, BigDecimal unitPrice) {}

    record PlaceOrderBody(String customerId, List<LineBody> lines) {}

    private final PlaceOrderInputBoundary placeOrder;
    private final CancelOrderInputBoundary cancelOrder;
    private final ShipOrderInputBoundary shipOrder;
    private final ViewOrderInputBoundary viewOrder;
    private final ListOrdersInputBoundary listOrders;

    CleanOrderController(
            PlaceOrderInputBoundary placeOrder,
            CancelOrderInputBoundary cancelOrder,
            ShipOrderInputBoundary shipOrder,
            ViewOrderInputBoundary viewOrder,
            ListOrdersInputBoundary listOrders) {
        this.placeOrder = placeOrder;
        this.cancelOrder = cancelOrder;
        this.shipOrder = shipOrder;
        this.viewOrder = viewOrder;
        this.listOrders = listOrders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderViewModel place(@RequestBody PlaceOrderBody body) {
        List<LineBody> lines = body.lines() == null ? List.of() : body.lines();
        PlaceOrderRequest request = new PlaceOrderRequest(
                body.customerId(),
                lines.stream()
                        .map(l -> new PlaceOrderRequest.Item(l.productId(), l.quantity(), l.unitPrice()))
                        .toList());
        OrderPresenter presenter = new OrderPresenter();
        placeOrder.execute(request, presenter);
        return presenter.viewModel();
    }

    @GetMapping("/{id}")
    OrderViewModel get(@PathVariable UUID id) {
        OrderPresenter presenter = new OrderPresenter();
        viewOrder.execute(new ViewOrderRequest(id), presenter);
        return presenter.viewModel();
    }

    @GetMapping
    List<OrderViewModel> list() {
        OrderListPresenter presenter = new OrderListPresenter();
        listOrders.execute(presenter);
        return presenter.viewModels();
    }

    @PostMapping("/{id}/cancel")
    OrderViewModel cancel(@PathVariable UUID id) {
        OrderPresenter presenter = new OrderPresenter();
        cancelOrder.execute(new CancelOrderRequest(id), presenter);
        return presenter.viewModel();
    }

    @PostMapping("/{id}/ship")
    OrderViewModel ship(@PathVariable UUID id) {
        OrderPresenter presenter = new OrderPresenter();
        shipOrder.execute(new ShipOrderRequest(id), presenter);
        return presenter.viewModel();
    }
}
