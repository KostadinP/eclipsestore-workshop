package com.example.eclipsestoreworkshop.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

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
 * <p>
 * Thread-safety (Task 4):
 * - Uses ReadWriteLock to protect concurrent access
 * - Multiple threads can read simultaneously
 * - Write operations are exclusive
 */
@Repository
public class EclipseStoreRecipeRepository implements RecipeRepository {

    private final EmbeddedStorageManager storageManager;
    private final DataRoot dataRoot;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public EclipseStoreRecipeRepository(EmbeddedStorageManager storageManager, DataRoot dataRoot) {
        this.storageManager = storageManager;
        this.dataRoot = dataRoot;
    }

    @Override
    public Recipe save(Recipe recipe) {
        lock.writeLock().lock();
        try {
            boolean exists = dataRoot.getRecipeIndex().containsKey(recipe.getId());

            if (!exists) {
                dataRoot.getRecipes().add(recipe);
                dataRoot.getRecipeIndex().put(recipe.getId(), recipe);
                storageManager.store(dataRoot.getRecipes());
                storageManager.store(dataRoot.getRecipeIndex());
            } else {
                storageManager.store(recipe);
            }
            return recipe;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public Optional<Recipe> findById(UUID id) {
        lock.readLock().lock();
        try {
            return Optional.ofNullable(dataRoot.getRecipeIndex().get(id));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<Recipe> findAll() {
        lock.readLock().lock();
        try {
            return List.copyOf(dataRoot.getRecipes());
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<Recipe> findByTitleContaining(String searchTerm) {
        lock.readLock().lock();
        try {
            return dataRoot.getRecipes().stream()
                    .filter(recipe -> recipe.getTitle().toLowerCase()
                            .contains(searchTerm.toLowerCase()))
                    .toList();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void deleteById(UUID id) {
        lock.writeLock().lock();
        try {
            dataRoot.getRecipes().removeIf(recipe -> recipe.getId().equals(id));
            dataRoot.getRecipeIndex().remove(id);
            storageManager.store(dataRoot.getRecipes());
            storageManager.store(dataRoot.getRecipeIndex());
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public long count() {
        lock.readLock().lock();
        try {
            return dataRoot.getRecipes().size();
        } finally {
            lock.readLock().unlock();
        }
    }

}
