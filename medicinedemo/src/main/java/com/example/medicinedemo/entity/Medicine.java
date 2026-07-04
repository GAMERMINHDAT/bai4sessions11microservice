package com.example.medicinedemo.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;  // <-- Đổi từ javax sang jakarta
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "medicines")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Medicine implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "active_ingredient", nullable = false)
    private String activeIngredient;

    @Column(name = "manufacturer")
    private String manufacturer;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "quantity_in_stock")
    private Integer quantityInStock;

    @Column(name = "status_stock")
    private String statusStock;

    public void updateStatusStock() {
        if (quantityInStock == null || quantityInStock <= 0) {
            this.statusStock = "OUT_OF_STOCK";
        } else if (quantityInStock < 10) {
            this.statusStock = "LOW_STOCK";
        } else {
            this.statusStock = "IN_STOCK";
        }
    }
}