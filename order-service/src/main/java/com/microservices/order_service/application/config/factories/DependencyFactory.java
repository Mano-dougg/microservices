package com.microservices.order_service.application.config.factories;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.microservices.order_service.application.controllers.OrderController;
import com.microservices.order_service.application.usecases.CreateOrderUseCase;
import com.microservices.order_service.infrastructure.message.impl.MessageProducerRabbitMQ;
import com.microservices.order_service.infrastructure.message.interfaces.IMessageProducer;
import com.microservices.order_service.infrastructure.repository.impl.OrderRepositoryImpl;
import com.microservices.order_service.infrastructure.repository.interfaces.IOrderRepository;
import com.microservices.order_service.infrastructure.services.IProductService;
import com.microservices.order_service.infrastructure.services.ProductService;

@Configuration
public class DependencyFactory {

    @Bean
    public IOrderRepository orderRepository() {
        return new OrderRepositoryImpl();
    }

    @Bean
    public IMessageProducer messageProducer(RabbitTemplate rabbitTemplate) {
        return new MessageProducerRabbitMQ(rabbitTemplate);
    }

    @Bean
    public IProductService productService() {
        return new ProductService();
    }

    @Bean
    public CreateOrderUseCase createOrderUseCase(IOrderRepository orderRepository, IMessageProducer messageProducer, IProductService productService) {
        return new CreateOrderUseCase(orderRepository, messageProducer, productService);
    }

    @Bean
    public OrderController orderController(CreateOrderUseCase createOrderUseCase) {
        return new OrderController(createOrderUseCase);
    }
}
