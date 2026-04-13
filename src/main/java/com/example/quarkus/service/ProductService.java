package com.example.quarkus.service;

import com.example.quarkus.dto.ProductUpdate;
import com.example.quarkus.entity.Product;
import com.example.quarkus.enums.Category;
import com.example.quarkus.mapper.ProductMapper;
import com.example.quarkus.repository.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class ProductService {

    @Inject
    ProductMapper mapper;

    @Inject
    ProductRepository repository;

    public List<Product> findAll() {
        return repository.listAll();
    }

    public List<Product> listByCategory(Category category) {
        return repository.findByCategory(category);
    }

    public List<Product> listerInStock() {
        return repository.findInStock();
    }

    public List<Product> search(String word) {
        return repository.search(word);
    }

    public Product findById(Long id) {
        Product p = repository.findById(id);
        if (p == null) throw new NotFoundException("Product not found : " + id);
        return p;
    }

    @Transactional //needed cause is a writable action(persist,delete,update).
    public Product create(Product p) {
        repository.persist(p);//hibernate generate the id and set it in the object
        return p;
    }

    @Transactional//Take care, auto commit - detach the entity if you do not want to persist it
    public Product update(Long id, ProductUpdate update) {
        Product p = repository.findById(id);
        if (p == null) throw new NotFoundException("Product not found : " + id);
        //hibernate check each changes. Null check avoid to involuntarily erase a value
        mapper.updateFromDto(update,p);
        return p;                         // Do not persist — Panache detect automatically changes
    }

    @Transactional
    public void delete(Long id) {
        boolean deleted = repository.deleteById(id);
        if (!deleted) throw new NotFoundException("Product not found : " + id);
    }
}