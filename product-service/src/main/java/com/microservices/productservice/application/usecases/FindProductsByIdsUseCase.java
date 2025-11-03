package com.microservices.productservice.application.usecases;

import java.util.List;

import com.microservices.productservice.domain.model.Product;
import com.microservices.productservice.infrastructure.repository.interfaces.IProductRepository;

public class FindProductsByIdsUseCase {
    private final IProductRepository productRepository;

    public FindProductsByIdsUseCase(IProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> execute(List<Long> ids) {
        return productRepository.findByIds(ids);
    }
}
