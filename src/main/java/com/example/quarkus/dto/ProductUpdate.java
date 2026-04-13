package com.example.quarkus.dto;

import com.example.quarkus.enums.Category;
//we havecreated a dto for update to skip validation field
public class ProductUpdate {

    public String name;

    public String description;

    public Double price;

    public Integer stock = 0;

    public Category category;

}
