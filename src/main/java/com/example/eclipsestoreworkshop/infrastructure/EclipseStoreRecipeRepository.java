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
        // TODO: Implement save method in Task 2
        throw new UnsupportedOperationException("save method is not yet implemented");
    }

    @Override
    public Optional<Recipe> findById(UUID id) {
        // TODO: Implement findById method in Task 2
        throw new UnsupportedOperationException("findById method is not yet implemented");
    }

    @Override
    public List<Recipe> findAll() {
        // TODO: Implement findAll method in Task 2
        throw new UnsupportedOperationException("findAll method is not yet implemented");
    }

    @Override
    public List<Recipe> findByTitleContaining(String searchTerm) {
        // TODO: Implement findByTitleContaining method in Task 2
        throw new UnsupportedOperationException("findByTitleContaining method is not yet implemented");
    }

    @Override
    public void deleteById(UUID id) {
        // TODO: Implement deleteById method in Task 2
        throw new UnsupportedOperationException("deleteById method is not yet implemented");
    }

    @Override
    public long count() {
        // TODO: Implement count method in Task 2
        throw new UnsupportedOperationException("count method is not yet implemented");
    }

}
