package com.example.quarkus.mapper;

import com.example.quarkus.dto.ProductUpdate;
import com.example.quarkus.entity.Product;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped //equivalent to @component <-- singleton
  public class ProductMapper {

    //we map each field from the dto to the entity
      public void updateFromDto(ProductUpdate dto, Product entity) {
          if (dto.name != null)        entity.name = dto.name;
          if (dto.description != null) entity.description = dto.description;
          if (dto.price != null)       entity.price = dto.price;
          if (dto.stock != null)      entity.stock = dto.stock;
          if (dto.category != null)    entity.category = dto.category;
      }


  }