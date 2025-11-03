package com.microservices.order_service.infrastructure.services;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.microservices.order_service.domain.model.Product;

public class ProductService implements IProductService {
    private static final String PRODUCT_SERVICE_URL = "http://host.docker.internal:8082/product";
    private RestTemplate restTemplate;

    public ProductService() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public List<Product> findProductsByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Construir a URL com os IDs como parâmetros de consulta
        String idsParam = ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        String url = UriComponentsBuilder.fromHttpUrl(PRODUCT_SERVICE_URL + "/ids")
                .queryParam("ids", idsParam)
                .toUriString();
        
        Product[] products = restTemplate.getForObject(url, Product[].class);
        return products != null ? Arrays.asList(products) : Collections.emptyList();
    }
}
