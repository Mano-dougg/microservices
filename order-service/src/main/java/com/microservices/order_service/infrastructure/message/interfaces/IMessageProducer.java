package com.microservices.order_service.infrastructure.message.interfaces;

import com.microservices.order_service.domain.model.Order;

public interface IMessageProducer {
    void send(Order order);
}
