package com.example.eclipsestoreworkshop.storage;

import com.example.eclipsestoreworkshop.domain.Product;
import com.example.eclipsestoreworkshop.domain.Recipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DataRoot {
    private final List<Recipe> recipes = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();
    private final Map<UUID, Recipe> recipeIndex = new HashMap<>();

    public List<Recipe> getRecipes() {
        return recipes;
    }

    public List<Product> getProducts() {
        return products;
    }

    public Map<UUID, Recipe> getRecipeIndex() {
        return recipeIndex;
    }
}
