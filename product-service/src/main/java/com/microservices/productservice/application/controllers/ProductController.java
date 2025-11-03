package com.microservices.productservice.application.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.microservices.productservice.application.DTO.CreateProductDTO;
import com.microservices.productservice.application.DTO.UpdateProductDTO;
import com.microservices.productservice.application.usecases.CreateProductUseCase;
import com.microservices.productservice.application.usecases.FindAllProductsUseCase;
import com.microservices.productservice.application.usecases.FindProductsByIdsUseCase;
import com.microservices.productservice.application.usecases.UpdateProductUseCase;
import com.microservices.productservice.domain.model.Product;

@RestController
@RequestMapping("/product")
public class ProductController {
    private CreateProductUseCase createProductUseCase;
    private FindAllProductsUseCase findAllProductsUseCase;
    private FindProductsByIdsUseCase findProductsByIdsUseCase;
    private UpdateProductUseCase updateProductUseCase;

    public ProductController(
        CreateProductUseCase createProductUseCase, 
        FindAllProductsUseCase findAllProductsUseCase,
        FindProductsByIdsUseCase findProductsByIdsUseCase,
        UpdateProductUseCase updateProductUseCase) {
        this.createProductUseCase = createProductUseCase;
        this.findAllProductsUseCase = findAllProductsUseCase;
        this.findProductsByIdsUseCase = findProductsByIdsUseCase;
        this.updateProductUseCase = updateProductUseCase;
    }

    @PostMapping
    public ResponseEntity<String> createProduct(@RequestBody CreateProductDTO product) {
        this.createProductUseCase.execute(product);

        return ResponseEntity.status(HttpStatus.CREATED).body("produto criado com sucesso");
    }

    @GetMapping("/all")
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = findAllProductsUseCase.execute();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/ids")
    public ResponseEntity<List<Product>> getProductsByIds(@RequestParam List<Long> ids) {
        List<Product> products = findProductsByIdsUseCase.execute(ids);
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateProduct(@PathVariable Long id, @RequestBody UpdateProductDTO productDTO) {
        this.updateProductUseCase.execute(id, productDTO);
        return ResponseEntity.ok("Produto atualizado com sucesso");
    }
}
