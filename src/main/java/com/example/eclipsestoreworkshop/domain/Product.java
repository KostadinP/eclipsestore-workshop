package com.example.eclipsestoreworkshop.domain;

import java.util.UUID;

public class Product {
    private UUID id;
    private String name;
    private String brand;
    private String category;

    public Product(String name, String brand, String category) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.brand = brand;
        this.category = category;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
