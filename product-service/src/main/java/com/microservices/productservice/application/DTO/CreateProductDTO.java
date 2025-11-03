package com.microservices.productservice.application.DTO;

public record CreateProductDTO(String name, String description, String make, Double price) {
}