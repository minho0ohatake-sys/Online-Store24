package com.devcamp.apionline_store.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "product_lines")
public class ProductLine extends BaseEntity {

    @Column(name = "product_line", nullable = false, length = 50, unique = true)
    private String productLine;

    @Column(length = 2500)
    private String description;
}
