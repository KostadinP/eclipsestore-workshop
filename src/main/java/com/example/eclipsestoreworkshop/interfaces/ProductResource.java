package com.example.eclipsestoreworkshop.interfaces;

import java.util.UUID;

import com.example.eclipsestoreworkshop.domain.Product;

public record ProductResource(
        UUID id,
        String name,
        String brand,
        String category
) {
    public static ProductResource from(Product product) {
        if (product == null) {
            return null;
        }
        return new ProductResource(
                product.getId(),
                product.getName(),
                product.getBrand(),
                product.getCategory()
        );
    }
}
