package com.microservices.payment_service.infrastructure.message.interfaces;

import com.microservices.payment_service.domain.model.Order;

public interface IMessageProducer {
    void send(Order order);
}
