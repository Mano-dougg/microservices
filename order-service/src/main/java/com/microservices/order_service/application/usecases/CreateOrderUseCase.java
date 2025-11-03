package com.microservices.order_service.application.usecases;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.microservices.order_service.application.DTO.CreateOrderDTO;
import com.microservices.order_service.domain.model.Order;
import com.microservices.order_service.domain.model.Product;
import com.microservices.order_service.infrastructure.message.interfaces.IMessageProducer;
import com.microservices.order_service.infrastructure.repository.interfaces.IOrderRepository;
import com.microservices.order_service.infrastructure.services.IProductService;

public class CreateOrderUseCase {
    private IOrderRepository orderRepository;
    private IMessageProducer messageProducer;
    private IProductService productService;

    public CreateOrderUseCase(IOrderRepository orderRepository, IMessageProducer messageProducer, IProductService productService) {
        this.orderRepository = orderRepository;
        this.messageProducer = messageProducer;
        this.productService = productService;
    }

    public void execute(CreateOrderDTO createOrderDTO) {
        List<Product> products = productService.findProductsByIds(createOrderDTO.items());
        List<Long> productIds = products.stream().map(Product::getId).collect(Collectors.toList());
        double total = products.stream().mapToDouble(Product::getPrice).sum();

        Order order = new Order(
            createOrderDTO.clientId(), 
            "AWAITING_PAYMENT",
            total,
            productIds
        );

        Order savedOrder = orderRepository.save(order);
        messageProducer.send(savedOrder);
    }
}
