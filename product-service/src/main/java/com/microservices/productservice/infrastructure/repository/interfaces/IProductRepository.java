package com.microservices.productservice.infrastructure.repository.interfaces;

import java.util.List;
import java.util.Optional;
import com.microservices.productservice.domain.model.Product;

public interface IProductRepository {
    void save(Product product);
    Optional<Product> findById(Long id);
    List<Product> findAll();
    List<Product> findByIds(List<Long> ids);
    void update(Product product);
    void delete(Long id);
}
