package com.microservices.productservice.application.usecases;

import java.util.List;
import com.microservices.productservice.domain.model.Product;
import com.microservices.productservice.infrastructure.repository.interfaces.IProductRepository;

public class FindAllProductsUseCase {
    private final IProductRepository productRepository;

    public FindAllProductsUseCase(IProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> execute() {
        return productRepository.findAll();
    }
}
