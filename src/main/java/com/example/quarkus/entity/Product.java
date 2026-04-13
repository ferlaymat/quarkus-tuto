package com.example.quarkus.entity;

import com.example.quarkus.enums.Category;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Table(name = "product")
@DynamicUpdate
public class Product {

    @Id @GeneratedValue
    public Long id;

    @NotBlank(message = "name is mandatory")
    @Size(min = 2, max = 100)
    @Column(nullable = false)
    public String name;

    @Size(max = 500)
    public String description;

    @NotNull(message = "price is mandatory")
    @DecimalMin(value = "0.0", inclusive = false, message = "price must be positive")
    @Column(nullable = false)
    public Double price;

    @Min(value = 0, message = "stock must be positive")
    @Column(nullable = false)
    public Integer stock = 0;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public Category category;



}