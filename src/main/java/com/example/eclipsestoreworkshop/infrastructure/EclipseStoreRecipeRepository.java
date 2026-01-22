package com.example.eclipsestoreworkshop.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.eclipse.store.storage.embedded.types.EmbeddedStorageManager;
import org.springframework.stereotype.Repository;

import com.example.eclipsestoreworkshop.domain.Recipe;
import com.example.eclipsestoreworkshop.storage.DataRoot;
import com.example.eclipsestoreworkshop.storage.RecipeRepository;

/**
 * EclipseStore implementation of RecipeRepository.
 * <p>
 * Workshop participants will implement the methods in Task 2.
 * <p>
 * Key concepts to remember:
 * - Call storageManager.store() to persist changes
 * - Store the collection (dataRoot.getRecipes()) when adding/removing items
 * - Store the entity when modifying its fields
 * - Use Java Streams for querying in-memory collections
 */
@Repository
public class EclipseStoreRecipeRepository implements RecipeRepository {

    private final EmbeddedStorageManager storageManager;
    private final DataRoot dataRoot;

    public EclipseStoreRecipeRepository(EmbeddedStorageManager storageManager, DataRoot dataRoot) {
        this.storageManager = storageManager;
        this.dataRoot = dataRoot;
    }

    @Override
    public Recipe save(Recipe recipe) {
        Optional<Recipe> existing = findById(recipe.getId());
        if (existing.isEmpty()) {
            dataRoot.getRecipes().add(recipe);
            storageManager.store(dataRoot.getRecipes());
        } else {
            storageManager.store(recipe);
        }
        return recipe;
    }

    @Override
    public Optional<Recipe> findById(UUID id) {
        return dataRoot.getRecipes().stream()
                .filter(recipe -> recipe.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Recipe> findAll() {
        return List.copyOf(dataRoot.getRecipes());
    }

    @Override
    public List<Recipe> findByTitleContaining(String searchTerm) {
        return dataRoot.getRecipes().stream()
                .filter(recipe -> recipe.getTitle().toLowerCase()
                        .contains(searchTerm.toLowerCase()))
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        dataRoot.getRecipes().removeIf(recipe -> recipe.getId().equals(id));
        storageManager.store(dataRoot.getRecipes());
    }

    @Override
    public long count() {
        return dataRoot.getRecipes().size();
    }

}
