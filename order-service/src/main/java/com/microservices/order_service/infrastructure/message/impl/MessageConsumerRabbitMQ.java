// package com.microservices.order_service.infrastructure.message.impl;

// import org.springframework.amqp.rabbit.annotation.RabbitListener;
// import org.springframework.stereotype.Component;

// import com.microservices.order_service.application.config.rabbitmq.RabbitMQConfig;
// import com.microservices.order_service.infrastructure.message.interfaces.IMessageConsumer;

// @Component
// public class MessageConsumerRabbitMQ implements IMessageConsumer {

//     @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
//     @Override
//     public void receive(String message) {
//         System.out.println("📩 Mensagem recebida: " + message);
//     }
// }
