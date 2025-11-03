package com.microservices.productservice.application.DTO;

public record UpdateProductDTO(String name, String description, String make, Double price) {
}