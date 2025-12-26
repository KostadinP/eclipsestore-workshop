package com.example.eclipsestoreworkshop.interfaces;

import com.example.eclipsestoreworkshop.application.RecipeService;
import com.example.eclipsestoreworkshop.domain.NotFoundException;
import com.example.eclipsestoreworkshop.domain.Recipe;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Recipe operations.
 * Participants will use these endpoints to test their repository.
 */
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @PostMapping
    public ResponseEntity<RecipeResource> createRecipe(@Valid @RequestBody RecipeResource recipeResource) {
        Recipe created = recipeService.createRecipe(
                recipeResource.title(),
                recipeResource.description(),
                recipeResource.prepTimeMinutes(),
                recipeResource.cookTimeMinutes(),
                recipeResource.servings(),
                recipeResource.ingredients(),
                recipeResource.steps(),
                recipeResource.product()
        );

        RecipeResource createdResource = RecipeResource.from(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdResource);
    }

    @GetMapping
    public ResponseEntity<List<RecipeResource>> getAllRecipes() {
        List<Recipe> recipes = recipeService.getAllRecipes();
        List<RecipeResource> recipeResources = RecipeResource.from(recipes);
        return ResponseEntity.ok(recipeResources);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecipeResource> getRecipeById(@PathVariable UUID id) {
        Recipe recipe = recipeService.getRecipe(id);
        RecipeResource recipeResource = RecipeResource.from(recipe);
        return ResponseEntity.ok(recipeResource);
    }

    @GetMapping("/search")
    public ResponseEntity<List<RecipeResource>> searchRecipes(@RequestParam("q") String searchTerm) {
        List<Recipe> recipes = recipeService.searchRecipes(searchTerm);
        List<RecipeResource> recipeResources = RecipeResource.from(recipes);
        return ResponseEntity.ok(recipeResources);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecipeResource> updateRecipe(@PathVariable UUID id,
                                                       @Valid @RequestBody RecipeResource recipeResource) {
        Recipe updated = recipeService.updateRecipe(
                id,
                recipeResource.title(),
                recipeResource.description(),
                recipeResource.prepTimeMinutes(),
                recipeResource.cookTimeMinutes(),
                recipeResource.servings(),
                recipeResource.ingredients(),
                recipeResource.steps(),
                recipeResource.product()
        );

        RecipeResource updatedResource = RecipeResource.from(updated);
        return ResponseEntity.ok(updatedResource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable UUID id) {
        recipeService.deleteRecipe(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countRecipes() {
        long count = recipeService.countRecipes();
        return ResponseEntity.ok(count);
    }

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail handleNotFoundException(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}
