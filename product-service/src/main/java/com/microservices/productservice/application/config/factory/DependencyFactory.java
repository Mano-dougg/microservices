package com.microservices.productservice.application.config.factory;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.microservices.productservice.application.controllers.ProductController;
import com.microservices.productservice.application.usecases.CreateProductUseCase;
import com.microservices.productservice.application.usecases.FindAllProductsUseCase;
import com.microservices.productservice.application.usecases.FindProductsByIdsUseCase;
import com.microservices.productservice.application.usecases.UpdateProductUseCase;
import com.microservices.productservice.infrastructure.repository.impl.ProductRepositoryImpl;
import com.microservices.productservice.infrastructure.repository.interfaces.IProductRepository;

@Configuration
public class DependencyFactory {
    @Bean
    public IProductRepository productRepository() {
        return new ProductRepositoryImpl();
    }

    @Bean
    public CreateProductUseCase createProductUseCase(IProductRepository productRepository) {
        return new CreateProductUseCase(productRepository);
    }

    @Bean
    public FindAllProductsUseCase findAllProductsUseCase(IProductRepository productRepository) {
        return new FindAllProductsUseCase(productRepository);
    }

    @Bean
    public FindProductsByIdsUseCase findProductsByIdsUseCase(IProductRepository productRepository) {
        return new FindProductsByIdsUseCase(productRepository);
    }
    
    @Bean
    public UpdateProductUseCase updateProductUseCase(IProductRepository productRepository) {
        return new UpdateProductUseCase(productRepository);
    }

    @Bean
    public ProductController productController(CreateProductUseCase createProductUseCase,
            FindAllProductsUseCase findAllProductsUseCase,
            FindProductsByIdsUseCase findProductsByIdsUseCase,
            UpdateProductUseCase updateProductUseCase) {
        return new ProductController(createProductUseCase, findAllProductsUseCase, findProductsByIdsUseCase, updateProductUseCase);
    }
}