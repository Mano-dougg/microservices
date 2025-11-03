package com.microservices.payment_service.domain.model;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor()
@NoArgsConstructor()
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private UUID clientId;

    private String status;

    private double total;

    private List<Long> items;

    public Order(UUID clientId, String status, double total, List<Long> items) {
        this.clientId = clientId;
        this.status = status;
        this.total = total;
        this.items = items;
    }
}

