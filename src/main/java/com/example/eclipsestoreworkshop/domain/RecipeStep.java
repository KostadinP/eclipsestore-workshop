package com.example.eclipsestoreworkshop.domain;

public class RecipeStep {
    private int stepNumber;
    private String description;
    private int durationMinutes;

    public RecipeStep() {
    }

    public RecipeStep(int stepNumber, String description, int durationMinutes) {
        this.stepNumber = stepNumber;
        this.description = description;
        this.durationMinutes = durationMinutes;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
