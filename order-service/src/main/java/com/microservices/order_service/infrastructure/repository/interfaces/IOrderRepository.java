package com.microservices.order_service.infrastructure.repository.interfaces;

import java.util.List;
import java.util.Optional;

import com.microservices.order_service.domain.model.Order;

public interface IOrderRepository {
    public Order save(Order order);
    public Optional<Order> findById(Long id);
    public List<Order> findAll();
    public void update(Order order);
    public void deleteById(Long id);
}
