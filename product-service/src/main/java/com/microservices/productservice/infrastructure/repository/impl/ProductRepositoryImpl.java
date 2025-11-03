package com.microservices.productservice.infrastructure.repository.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import com.microservices.productservice.domain.model.Product;
import com.microservices.productservice.infrastructure.repository.interfaces.IProductRepository;

public class ProductRepositoryImpl implements IProductRepository {

    @Autowired
    private ProductRepositoryJpa productRepository;

    @Override
    public void save(Product product) {
        productRepository.save(product);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> findByIds(List<Long> ids) {
        return productRepository.findAllById(ids);
    }

    @Override
    public void update(Product product) {
        productRepository.save(product);
    }

    @Override
    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}
