package com.example.app.payexample.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @Column(name = "`id`", length = 50, nullable = false)
    private String id;

    @Column(name = "customer_name", length = 45)
    private String customerName;

    @Column(name = "customer_phone", length = 45)
    private String customerPhone;

    @Column(name = "order_info", length = 200)
    private String orderInfo;

    @Column(name = "total_amount", precision = 20)
    private BigDecimal totalAmount;
}
