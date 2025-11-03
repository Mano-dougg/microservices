package com.microservices.order_service.infrastructure.message.impl;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.microservices.order_service.application.config.rabbitmq.RabbitMQConfig;
import com.microservices.order_service.domain.model.Order;
import com.microservices.order_service.infrastructure.message.interfaces.IMessageProducer;

@Service
public class MessageProducerRabbitMQ implements IMessageProducer {
    private final RabbitTemplate rabbitTemplate;

    public MessageProducerRabbitMQ(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void send(Order order) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                order
        );
        System.out.println("📤 Order enviada: " + order);
    }
}
