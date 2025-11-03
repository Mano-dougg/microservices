package com.microservices.order_service.application.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.microservices.order_service.application.DTO.CreateOrderDTO;
import com.microservices.order_service.application.usecases.CreateOrderUseCase;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private CreateOrderUseCase createOrderUseCase;

    public OrderController(CreateOrderUseCase createOrderUseCase) {
        this.createOrderUseCase = createOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderDTO createOrderDTO) {
        createOrderUseCase.execute(createOrderDTO);
        return ResponseEntity.status(201).build();
    }
}
