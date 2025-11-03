package com.microservices.order_service.infrastructure.services;

import java.util.List;

import com.microservices.order_service.domain.model.Product;

public interface IProductService {
    List<Product> findProductsByIds(List<Long> productIds);
}