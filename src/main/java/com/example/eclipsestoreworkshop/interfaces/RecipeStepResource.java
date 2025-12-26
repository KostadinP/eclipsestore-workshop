package com.example.eclipsestoreworkshop.interfaces;

import com.example.eclipsestoreworkshop.domain.RecipeStep;

public record RecipeStepResource(
        int stepNumber,
        String description,
        int durationMinutes
) {
    public static RecipeStepResource from(RecipeStep step) {
        if (step == null) {
            return null;
        }
        return new RecipeStepResource(
                step.getStepNumber(),
                step.getDescription(),
                step.getDurationMinutes()
        );
    }
}
