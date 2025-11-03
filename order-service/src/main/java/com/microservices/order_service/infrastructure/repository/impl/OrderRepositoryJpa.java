package com.microservices.order_service.infrastructure.repository.impl;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.microservices.order_service.domain.model.Order;

public interface OrderRepositoryJpa extends JpaRepository<Order, Long> {
   Optional<Order> findById(Long id);
   void deleteById(Long id);
}