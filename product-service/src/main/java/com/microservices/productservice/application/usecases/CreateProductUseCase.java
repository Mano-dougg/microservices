package com.microservices.productservice.application.usecases;

import com.microservices.productservice.application.DTO.CreateProductDTO;
import com.microservices.productservice.domain.model.Product;
import com.microservices.productservice.infrastructure.repository.interfaces.IProductRepository;

public class CreateProductUseCase {
    private final IProductRepository productRepository;

    public CreateProductUseCase(IProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(CreateProductDTO createProductDTO) {
        Product newProduct = new Product(
                createProductDTO.name(),
                createProductDTO.make(),
                createProductDTO.description(),
                createProductDTO.price()
        );
        productRepository.save(newProduct);
    }
}
