package com.microservices.order_service.domain.model;

import lombok.Getter;

@Getter
public class Product {
    private Long id;
    private String name;
    private double price;
}
