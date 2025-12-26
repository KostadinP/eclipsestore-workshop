package com.example.eclipsestoreworkshop.interfaces;

import com.example.eclipsestoreworkshop.domain.Ingredient;

public record IngredientResource(
        String name,
        String quantity,
        String unit
) {
    public static IngredientResource from(Ingredient ingredient) {
        if (ingredient == null) {
            return null;
        }
        return new IngredientResource(
                ingredient.getName(),
                ingredient.getQuantity(),
                ingredient.getUnit()
        );
    }
}
