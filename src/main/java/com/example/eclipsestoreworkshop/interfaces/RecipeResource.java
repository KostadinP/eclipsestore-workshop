package com.example.eclipsestoreworkshop.interfaces;

import java.util.List;
import java.util.UUID;
import jakarta.validation.constraints.NotNull;

import com.example.eclipsestoreworkshop.domain.Recipe;

public record RecipeResource(
        UUID id,
        @NotNull String title,
        String description,
        int prepTimeMinutes,
        int cookTimeMinutes,
        int servings,
        List<IngredientResource> ingredients,
        List<RecipeStepResource> steps,
        ProductResource product
) {
    public static RecipeResource from(Recipe recipe) {
        if (recipe == null) {
            return null;
        }

        List<IngredientResource> ingredientResources = recipe.getIngredients() != null
                ? recipe.getIngredients().stream()
                .map(IngredientResource::from)
                .toList()
                : null;

        List<RecipeStepResource> stepResources = recipe.getSteps() != null
                ? recipe.getSteps().stream()
                .map(RecipeStepResource::from)
                .toList()
                : null;

        ProductResource productResource = ProductResource.from(recipe.getProduct());

        return new RecipeResource(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getPrepTimeMinutes(),
                recipe.getCookTimeMinutes(),
                recipe.getServings(),
                ingredientResources,
                stepResources,
                productResource
        );
    }

    public static List<RecipeResource> from(List<Recipe> recipes) {
        if (recipes == null) {
            return List.of();
        }
        return recipes.stream()
                .map(RecipeResource::from)
                .toList();
    }
}
