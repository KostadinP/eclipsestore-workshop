package com.example.eclipsestoreworkshop.storage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.eclipsestoreworkshop.domain.Product;

public interface ProductRepository {
    Product save(Product product);

    Optional<Product> findById(UUID id);

    List<Product> findAll();

    List<Product> findByNameContaining(String name);

    List<Product> findByCategory(String category);

    void deleteById(UUID id);

    long count();
}
