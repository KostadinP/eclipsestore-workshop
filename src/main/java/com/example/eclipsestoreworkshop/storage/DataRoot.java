package com.example.eclipsestoreworkshop.storage;

import com.example.eclipsestoreworkshop.domain.Product;
import com.example.eclipsestoreworkshop.domain.Recipe;

import java.util.ArrayList;
import java.util.List;

public class DataRoot {
    private final List<Recipe> recipes = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();

    public List<Recipe> getRecipes() {
        return recipes;
    }

    public List<Product> getProducts() {
        return products;
    }
}
