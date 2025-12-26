package com.example.eclipsestoreworkshop.application;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.eclipsestoreworkshop.domain.Ingredient;
import com.example.eclipsestoreworkshop.domain.NotFoundException;
import com.example.eclipsestoreworkshop.domain.Product;
import com.example.eclipsestoreworkshop.domain.Recipe;
import com.example.eclipsestoreworkshop.domain.RecipeStep;
import com.example.eclipsestoreworkshop.interfaces.IngredientResource;
import com.example.eclipsestoreworkshop.interfaces.ProductResource;
import com.example.eclipsestoreworkshop.interfaces.RecipeStepResource;
import com.example.eclipsestoreworkshop.storage.RecipeRepository;

/**
 * Service layer for Recipe operations.
 * Participants will test this with their repository implementation.
 */
@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    public Recipe createRecipe(String title, String description, int prepTimeMinutes,
                               int cookTimeMinutes, int servings, List<IngredientResource> ingredients,
                               List<RecipeStepResource> steps, ProductResource product) {
        Recipe recipe = new Recipe(title, description);
        recipe.setPrepTimeMinutes(prepTimeMinutes);
        recipe.setCookTimeMinutes(cookTimeMinutes);
        recipe.setServings(servings);

        // Add ingredients if provided
        if (ingredients != null) {
            for (IngredientResource ingredientResource : ingredients) {
                recipe.addIngredient(new Ingredient(
                        ingredientResource.name(),
                        ingredientResource.quantity(),
                        ingredientResource.unit()
                ));
            }
        }

        // Add steps if provided
        if (steps != null) {
            for (RecipeStepResource stepResource : steps) {
                recipe.addStep(new RecipeStep(
                        stepResource.stepNumber(),
                        stepResource.description(),
                        stepResource.durationMinutes()
                ));
            }
        }

        // Add product if provided
        if (product != null) {
            Product productEntity = new Product(
                    product.name(),
                    product.brand(),
                    product.category()
            );
            if (product.id() != null) {
                productEntity.setId(product.id());
            }
            recipe.setProduct(productEntity);
        }

        return recipeRepository.save(recipe);
    }

    public Recipe getRecipe(UUID id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recipe not found with id: " + id));
    }

    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll();
    }

    public List<Recipe> searchRecipes(String searchTerm) {
        return recipeRepository.findByTitleContaining(searchTerm);
    }

    public Recipe updateRecipe(UUID id, String title, String description, int prepTimeMinutes,
                               int cookTimeMinutes, int servings, List<IngredientResource> ingredients,
                               List<RecipeStepResource> steps, ProductResource product) {
        Recipe existing = getRecipe(id);

        // Handle ingredients first - clear existing and add new ones if provided
        if (ingredients != null) {
            existing.getIngredients().clear();
            for (IngredientResource ingredientResource : ingredients) {
                existing.addIngredient(new Ingredient(
                        ingredientResource.name(),
                        ingredientResource.quantity(),
                        ingredientResource.unit()
                ));
            }
        }

        // Handle steps - clear existing and add new ones if provided
        if (steps != null) {
            existing.getSteps().clear();
            for (RecipeStepResource stepResource : steps) {
                existing.addStep(new RecipeStep(
                        stepResource.stepNumber(),
                        stepResource.description(),
                        stepResource.durationMinutes()
                ));
            }
        }

        // Handle product if provided
        if (product != null) {
            Product productEntity = new Product(
                    product.name(),
                    product.brand(),
                    product.category()
            );
            if (product.id() != null) {
                productEntity.setId(product.id());
            }
            existing.setProduct(productEntity);
        }

        // Update basic fields using updateFrom, which preserves ingredients and steps we just set
        Recipe updatedRecipe = new Recipe(title, description);
        updatedRecipe.setPrepTimeMinutes(prepTimeMinutes);
        updatedRecipe.setCookTimeMinutes(cookTimeMinutes);
        updatedRecipe.setServings(servings);
        // Set the current ingredients, steps, and product so updateFrom doesn't overwrite them
        updatedRecipe.getIngredients().clear();
        updatedRecipe.getIngredients().addAll(existing.getIngredients());
        updatedRecipe.getSteps().clear();
        updatedRecipe.getSteps().addAll(existing.getSteps());
        updatedRecipe.setProduct(existing.getProduct());

        existing.updateFrom(updatedRecipe);

        return recipeRepository.save(existing);
    }

    public void deleteRecipe(UUID id) {
        recipeRepository.deleteById(id);
    }

    public long countRecipes() {
        return recipeRepository.count();
    }
}
