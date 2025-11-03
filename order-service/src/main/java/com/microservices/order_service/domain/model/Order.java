package com.microservices.order_service.domain.model;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")
@Data
@AllArgsConstructor()
@NoArgsConstructor()
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id")
    private UUID clientId;

    @Column(name = "status")
    private String status;

    @Column(name = "total")
    private double total;

    @ElementCollection
    private List<Long> items;

    public Order(UUID clientId, String status, double total, List<Long> items) {
        this.clientId = clientId;
        this.status = status;
        this.total = total;
        this.items = items;
    }
}

