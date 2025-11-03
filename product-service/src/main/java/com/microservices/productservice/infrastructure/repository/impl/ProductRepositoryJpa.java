package com.microservices.productservice.infrastructure.repository.impl;

import org.springframework.data.jpa.repository.JpaRepository;
import com.microservices.productservice.domain.model.Product;

public interface ProductRepositoryJpa extends JpaRepository<Product, Long> {

}
