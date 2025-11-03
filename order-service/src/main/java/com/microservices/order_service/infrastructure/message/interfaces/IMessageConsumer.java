package com.microservices.order_service.infrastructure.message.interfaces;

public interface IMessageConsumer {
    void receive(String message);
}
