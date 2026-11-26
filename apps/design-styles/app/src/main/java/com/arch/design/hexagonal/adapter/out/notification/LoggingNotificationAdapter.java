package com.arch.design.hexagonal.adapter.out.notification;

import com.arch.design.hexagonal.application.port.out.OrderNotificationPort;
import com.arch.design.hexagonal.domain.Order;
import org.springframework.stereotype.Component;

/**
 * Second driven adapter. Here it just logs. Replace it with an email or message-broker
 * adapter and the core does not change, because it only knows OrderNotificationPort.
 */
@Component("hexagonalLoggingNotificationAdapter")
class LoggingNotificationAdapter implements OrderNotificationPort {

    private static final System.Logger LOG = System.getLogger(LoggingNotificationAdapter.class.getName());

    @Override
    public void orderChanged(Order order) {
        LOG.log(System.Logger.Level.INFO,
                "Order {0} for customer {1} is now {2}", order.id(), order.customerId(), order.status());
    }
}
