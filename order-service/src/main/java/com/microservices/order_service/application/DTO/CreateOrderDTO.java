package com.microservices.order_service.application.DTO;

import java.util.List;
import java.util.UUID;

public record CreateOrderDTO(UUID clientId, double total, List<Long> items) {
}
