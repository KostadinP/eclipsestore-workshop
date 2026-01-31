package com.example.eclipsestoreworkshop.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.eclipse.serializer.reference.Lazy;

public class Recipe {
    private UUID id;
    private String title;
    private String description;
    private int prepTimeMinutes;
    private int cookTimeMinutes;
    private int servings;
    private Lazy<List<Ingredient>> ingredients;
    private Lazy<List<RecipeStep>> steps;
    private Product product;
    private Instant createdAt;
    private Instant modifiedAt;

    public Recipe(String title, String description) {
        Objects.requireNonNull(title, "title cannot be null");
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.modifiedAt = Instant.now();
        this.title = title;
        this.description = description;
        this.ingredients = Lazy.Reference(new ArrayList<>());
        this.steps = Lazy.Reference(new ArrayList<>());
    }

    public void addIngredient(Ingredient ingredient) {
        this.ingredients.get().add(ingredient);
        this.modifiedAt = Instant.now();
    }

    public void addStep(RecipeStep step) {
        this.steps.get().add(step);
        this.modifiedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.modifiedAt = Instant.now();
    }

    public int getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    public void setPrepTimeMinutes(int prepTimeMinutes) {
        this.prepTimeMinutes = prepTimeMinutes;
        this.modifiedAt = Instant.now();
    }

    public int getCookTimeMinutes() {
        return cookTimeMinutes;
    }

    public void setCookTimeMinutes(int cookTimeMinutes) {
        this.cookTimeMinutes = cookTimeMinutes;
        this.modifiedAt = Instant.now();
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
        this.modifiedAt = Instant.now();
    }

    public List<Ingredient> getIngredients() {
        return ingredients.get();
    }

    public List<RecipeStep> getSteps() {
        return steps.get();
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
        this.modifiedAt = Instant.now();
    }

    public void updateFrom(Recipe updatedRecipe) {
        Objects.requireNonNull(updatedRecipe.getTitle(), "title cannot be null");
        this.title = updatedRecipe.getTitle();
        this.description = updatedRecipe.getDescription();
        this.prepTimeMinutes = updatedRecipe.getPrepTimeMinutes();
        this.cookTimeMinutes = updatedRecipe.getCookTimeMinutes();
        this.servings = updatedRecipe.getServings();
        this.product = updatedRecipe.getProduct();
        this.ingredients = Lazy.Reference(updatedRecipe.getIngredients() != null ? updatedRecipe.getIngredients() :
                new ArrayList<>());
        this.steps = Lazy.Reference(updatedRecipe.getSteps() != null ? updatedRecipe.getSteps() : new ArrayList<>());
        this.modifiedAt = Instant.now();
    }
}
