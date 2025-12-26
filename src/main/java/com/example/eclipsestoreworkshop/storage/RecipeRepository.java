package com.example.eclipsestoreworkshop.storage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.eclipsestoreworkshop.domain.Recipe;

public interface RecipeRepository {
    Recipe save(Recipe recipe);

    Optional<Recipe> findById(UUID id);

    List<Recipe> findAll();

    List<Recipe> findByTitleContaining(String title);

    void deleteById(UUID id);

    long count();
}
