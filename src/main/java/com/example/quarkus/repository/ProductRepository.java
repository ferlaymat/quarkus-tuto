package com.example.quarkus.repository;

import com.example.quarkus.entity.Product;
import com.example.quarkus.enums.Category;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class ProductRepository implements PanacheRepository<Product> {

    // Business queries
    //use Panacher helpers(list, find, count,etc...). In this case, you have to focus only on the where part
    //Do not manage select * from
    public List<Product> findByCategory(Category category) {
        return list("category", category);
    }

    public List<Product> findInStock() {
        return list("stock > 0");
    }

    public List<Product> search(String words) {
        return list("lower(name) like ?1 or lower(description) like ?1",
                "%" + words.toLowerCase() + "%");
    }
}
