package com.microservices.order_service.infrastructure.repository.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import com.microservices.order_service.domain.model.Order;
import com.microservices.order_service.infrastructure.repository.interfaces.IOrderRepository;

public class OrderRepositoryImpl implements IOrderRepository{
    @Autowired
    private OrderRepositoryJpa orderRepositoryJpa;

    @Override
    public Order save(Order order) {
        return orderRepositoryJpa.save(order);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orderRepositoryJpa.findById(id);
    }

    @Override
    public List<Order> findAll() {
        return orderRepositoryJpa.findAll();
    }

    @Override
    public void update(Order order) {
        orderRepositoryJpa.save(order);
    }

    @Override
    public void deleteById(Long id) {
        orderRepositoryJpa.deleteById(id);
    }
    
}
