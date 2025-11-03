package com.microservices.productservice.application.usecases;


import com.microservices.productservice.application.DTO.UpdateProductDTO;
import com.microservices.productservice.domain.model.Product;
import com.microservices.productservice.infrastructure.repository.interfaces.IProductRepository;

public class UpdateProductUseCase {
    private final IProductRepository productRepository;

    public UpdateProductUseCase(IProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(Long id, UpdateProductDTO updateProductDTO) {
        Product product = new Product(
                id,
                updateProductDTO.name(),
                updateProductDTO.make(),
                updateProductDTO.description(),
                updateProductDTO.price()
        );
        productRepository.update(product);
    }
}
