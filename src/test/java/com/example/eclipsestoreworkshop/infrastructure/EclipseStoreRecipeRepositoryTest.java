package com.example.eclipsestoreworkshop.infrastructure;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.eclipse.serializer.reference.Lazy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import com.example.eclipsestoreworkshop.domain.Ingredient;
import com.example.eclipsestoreworkshop.domain.Recipe;
import com.example.eclipsestoreworkshop.domain.RecipeStep;
import com.example.eclipsestoreworkshop.storage.RecipeRepository;

/**
 * Integration tests for EclipseStoreRecipeRepository implementation.
 * <p>
 * These tests verify that the EclipseStore-based repository implementation works correctly.
 * Participants should run these tests after implementing the repository methods in Task 2.
 * Note: These tests use the filesystem profile to avoid Docker dependency.
 * The test storage is created in ./test-storage and cleaned up after each test.
 * <p>
 */
@SpringBootTest(properties = {
        "spring.profiles.active=filesystem",
        "eclipsestore.storage-directory=./test-storage"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class EclipseStoreRecipeRepositoryTest {

    @Autowired
    private RecipeRepository recipeRepository;

    private static final Path TEST_STORAGE_PATH = Paths.get("./test-storage");

    @AfterEach
    void tearDown() throws IOException {
        // Clean up test storage after each test
        cleanupTestStorage();
    }

    private void cleanupTestStorage() throws IOException {
        if (Files.exists(TEST_STORAGE_PATH)) {
            try (Stream<Path> paths = Files.walk(TEST_STORAGE_PATH)) {
                paths.sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException _) {
                                // Ignore deletion errors during cleanup
                            }
                        });
            }
        }
    }

    @Test
    void save_withNewRecipe_shouldPersistAndReturnWithId() {
        Recipe recipe = new Recipe("Chocolate Chip Cookies", "Delicious homemade cookies");
        Ingredient flour = new Ingredient("Flour", "500", "grams");
        RecipeStep step = new RecipeStep(1, "Mix ingredients", 5);
        recipe.addIngredient(flour);
        recipe.addStep(step);

        Recipe saved = recipeRepository.save(recipe);

        assertThat(saved.getId())
                .as("Saved recipe should have an ID")
                .isNotNull();
        Optional<Recipe> found = recipeRepository.findById(saved.getId());
        assertThat(found)
                .as("Recipe should be found by ID")
                .isPresent()
                .get()
                .satisfies(r -> {
                    assertThat(r.getTitle()).isEqualTo("Chocolate Chip Cookies");
                    assertThat(r.getDescription()).isEqualTo("Delicious homemade cookies");
                    assertThat(r.getIngredients())
                            .hasSize(1)
                            .first()
                            .extracting(Ingredient::getName)
                            .isEqualTo("Flour");
                    assertThat(r.getSteps())
                            .hasSize(1)
                            .first()
                            .extracting(RecipeStep::getDescription)
                            .isEqualTo("Mix ingredients");
                });
    }

    @Test
    void findById_withExistingId_shouldReturnRecipe() {
        Recipe recipe = new Recipe("Findable Recipe", "Can you find me?");
        Recipe saved = recipeRepository.save(recipe);

        Optional<Recipe> found = recipeRepository.findById(saved.getId());

        assertThat(found)
                .as("Recipe should be found")
                .isPresent()
                .get()
                .satisfies(r -> {
                    assertThat(r.getTitle()).isEqualTo("Findable Recipe");
                    assertThat(r.getId()).isEqualTo(saved.getId());
                });
    }

    @Test
    void findById_withNonExistentId_shouldReturnEmpty() {
        UUID nonExistentId = UUID.randomUUID();

        Optional<Recipe> found = recipeRepository.findById(nonExistentId);

        assertThat(found)
                .as("Should return empty Optional for non-existent ID")
                .isEmpty();
    }

    @Test
    void findAll_withMultipleRecipes_shouldReturnAllRecipes() {
        long initialCount = recipeRepository.count();
        Recipe recipe1 = new Recipe("Recipe One", "First recipe");
        Recipe recipe2 = new Recipe("Recipe Two", "Second recipe");
        Recipe recipe3 = new Recipe("Recipe Three", "Third recipe");
        recipeRepository.save(recipe1);
        recipeRepository.save(recipe2);
        recipeRepository.save(recipe3);

        List<Recipe> all = recipeRepository.findAll();

        assertThat(all)
                .as("Should have 3 more recipes than initial count")
                .hasSize((int) (initialCount + 3))
                .extracting(Recipe::getTitle)
                .contains("Recipe One", "Recipe Two", "Recipe Three");
    }

    @Test
    void findAll_shouldReturnImmutableList() {
        Recipe recipe = new Recipe("Test Recipe", "Test Description");
        recipeRepository.save(recipe);

        List<Recipe> all = recipeRepository.findAll();

        Recipe newRecipe = new Recipe("Should Fail", "Can't add");
        assertThatThrownBy(() -> all.add(newRecipe))
                .as("Should not be able to modify the returned list")
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void findByTitleContaining_withMatchingTitle_shouldReturnMatchingRecipes() {
        Recipe chocolateCookies = new Recipe("Chocolate Chip Cookies", "Yummy");
        Recipe chocolateCake = new Recipe("Chocolate Cake", "Decadent");
        Recipe vanillaCupcakes = new Recipe("Vanilla Cupcakes", "Sweet");
        recipeRepository.save(chocolateCookies);
        recipeRepository.save(chocolateCake);
        recipeRepository.save(vanillaCupcakes);

        List<Recipe> chocolateRecipes = recipeRepository.findByTitleContaining("chocolate");

        assertThat(chocolateRecipes)
                .as("Should find 2 chocolate recipes")
                .hasSize(2)
                .allSatisfy(r -> assertThat(r.getTitle().toLowerCase()).contains("chocolate"));
    }

    @Test
    void findByTitleContaining_withNoMatches_shouldReturnEmptyList() {
        Recipe recipe = new Recipe("Vanilla Cake", "Sweet");
        recipeRepository.save(recipe);

        List<Recipe> found = recipeRepository.findByTitleContaining("nonexistent");

        assertThat(found)
                .as("Should return empty list when no matches found")
                .isEmpty();
    }

    @Test
    void deleteById_withExistingRecipe_shouldRemoveRecipe() {
        Recipe recipe = new Recipe("Delete Me", "I will be deleted");
        Recipe saved = recipeRepository.save(recipe);
        UUID id = saved.getId();
        assertThat(recipeRepository.findById(id))
                .as("Recipe should exist before deletion")
                .isPresent();
        long countBefore = recipeRepository.count();

        recipeRepository.deleteById(id);

        assertThat(recipeRepository.findById(id))
                .as("Recipe should not exist after deletion")
                .isEmpty();
        assertThat(recipeRepository.count())
                .as("Count should decrease by 1")
                .isEqualTo(countBefore - 1);
    }

    @Test
    void deleteById_withNonExistentId_shouldNotThrowException() {
        UUID nonExistentId = UUID.randomUUID();

        assertThatCode(() -> recipeRepository.deleteById(nonExistentId))
                .as("Deleting non-existent ID should not throw exception")
                .doesNotThrowAnyException();
    }

    @Test
    void save_withExistingRecipe_shouldUpdateRecipe() {
        Recipe recipe = new Recipe("Original Title", "Original Description");
        Ingredient sugar = new Ingredient("Sugar", "100", "grams");
        recipe.addIngredient(sugar);
        Recipe saved = recipeRepository.save(recipe);
        UUID id = saved.getId();

        saved.setDescription("Updated Description");
        recipeRepository.save(saved);

        Optional<Recipe> found = recipeRepository.findById(id);
        assertThat(found)
                .as("Recipe should still exist")
                .isPresent()
                .get()
                .satisfies(r -> {
                    assertThat(r.getTitle())
                            .as("Title should remain unchanged")
                            .isEqualTo("Original Title");
                    assertThat(r.getDescription())
                            .as("Description should be updated")
                            .isEqualTo("Updated Description");
                    assertThat(r.getIngredients())
                            .as("Ingredients should remain")
                            .hasSize(1)
                            .first()
                            .extracting(Ingredient::getName)
                            .isEqualTo("Sugar");
                });
    }

    @Test
    void count_withMultipleOperations_shouldReturnCorrectCount() {
        // Given: Initial count
        long initial = recipeRepository.count();

        // When: Adding recipes
        Recipe recipe1 = new Recipe("One", "First");
        Recipe saved1 = recipeRepository.save(recipe1);

        // Then: Count should increase
        assertThat(recipeRepository.count())
                .as("Count should increase by 1 after first save")
                .isEqualTo(initial + 1);

        // When: Adding another recipe
        Recipe recipe2 = new Recipe("Two", "Second");
        recipeRepository.save(recipe2);

        // Then: Count should increase again
        assertThat(recipeRepository.count())
                .as("Count should increase by 2 after second save")
                .isEqualTo(initial + 2);

        // When: Deleting a recipe
        recipeRepository.deleteById(saved1.getId());

        // Then: Count should decrease
        assertThat(recipeRepository.count())
                .as("Count should decrease by 1 after deletion")
                .isEqualTo(initial + 1);
    }

    @Test
    void save_withComplexObjectGraph_shouldPersistAllNestedObjects() {
        Recipe recipe = new Recipe("Complex Recipe", "Has many parts");
        Ingredient flour = new Ingredient("Flour", "500", "grams");
        Ingredient eggs = new Ingredient("Eggs", "3", "pieces");
        Ingredient milk = new Ingredient("Milk", "250", "milliliters");
        RecipeStep step1 = new RecipeStep(1, "Mix dry ingredients", 5);
        RecipeStep step2 = new RecipeStep(2, "Add wet ingredients", 3);
        RecipeStep step3 = new RecipeStep(3, "Bake at 180C", 30);
        recipe.addIngredient(flour);
        recipe.addIngredient(eggs);
        recipe.addIngredient(milk);
        recipe.addStep(step1);
        recipe.addStep(step2);
        recipe.addStep(step3);

        Recipe saved = recipeRepository.save(recipe);

        Optional<Recipe> found = recipeRepository.findById(saved.getId());
        assertThat(found)
                .as("Recipe should be found")
                .isPresent()
                .get()
                .satisfies(loaded -> {
                    // Verify ingredient count
                    assertThat(loaded.getIngredients())
                            .as("Should have 3 ingredients")
                            .hasSize(3);

                    // Verify steps count
                    assertThat(loaded.getSteps())
                            .as("Should have 3 steps")
                            .hasSize(3);

                    // Verify ingredients details
                    assertThat(loaded.getIngredients().get(0))
                            .extracting(Ingredient::getName, Ingredient::getQuantity)
                            .containsExactly("Flour", "500");

                    assertThat(loaded.getIngredients().get(1))
                            .extracting(Ingredient::getName, Ingredient::getQuantity)
                            .containsExactly("Eggs", "3");

                    assertThat(loaded.getIngredients().get(2))
                            .extracting(Ingredient::getName, Ingredient::getQuantity)
                            .containsExactly("Milk", "250");

                    // Verify steps details
                    assertThat(loaded.getSteps().get(0))
                            .extracting(RecipeStep::getStepNumber, RecipeStep::getDescription,
                                    RecipeStep::getDurationMinutes)
                            .containsExactly(1, "Mix dry ingredients", 5);

                    assertThat(loaded.getSteps().get(1))
                            .extracting(RecipeStep::getStepNumber, RecipeStep::getDescription,
                                    RecipeStep::getDurationMinutes)
                            .containsExactly(2, "Add wet ingredients", 3);

                    assertThat(loaded.getSteps().get(2))
                            .extracting(RecipeStep::getStepNumber, RecipeStep::getDescription,
                                    RecipeStep::getDurationMinutes)
                            .containsExactly(3, "Bake at 180C", 30);
                });
    }

    /**
     * Concurrency Tests for ReadWriteLock Implementation (Task 4)
     * These tests verify that the repository handles concurrent access correctly.
     */
    @Test
    void concurrentWrites_shouldNotCauseDataCorruption() throws InterruptedException {
        // When: Multiple threads write different recipes simultaneously
        int threadCount = 20;
        Thread[] threads = new Thread[threadCount];
        Recipe[] savedRecipes = new Recipe[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                Recipe recipe = new Recipe("Recipe " + index, "Description " + index);
                savedRecipes[index] = recipeRepository.save(recipe);
            });
        }

        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        // Then: All recipes should be saved correctly
        for (int i = 0; i < threadCount; i++) {
            assertThat(savedRecipes[i])
                    .as("Recipe %d should be saved", i)
                    .isNotNull();
            assertThat(savedRecipes[i].getId())
                    .as("Recipe %d should have an ID", i)
                    .isNotNull();

            Optional<Recipe> found = recipeRepository.findById(savedRecipes[i].getId());
            int finalI = i;
            assertThat(found)
                    .as("Recipe %d should be retrievable", i)
                    .isPresent()
                    .get()
                    .satisfies(r -> {
                        assertThat(r.getTitle()).isEqualTo("Recipe " + finalI);
                        assertThat(r.getDescription()).isEqualTo("Description " + finalI);
                    });
        }

        // Verify total count
        assertThat(recipeRepository.count())
                .as("All recipes should be counted")
                .isGreaterThanOrEqualTo(threadCount);
    }

    @Test
    void concurrentReadAndWrite_shouldMaintainConsistency() throws InterruptedException {
        // Given: Initial recipes
        Recipe recipe1 = new Recipe("Initial Recipe 1", "Description 1");
        Recipe recipe2 = new Recipe("Initial Recipe 2", "Description 2");
        recipeRepository.save(recipe1);
        recipeRepository.save(recipe2);

        // When: Some threads read while others write
        int readerCount = 100;
        int writerCount = 50;
        Thread[] threads = new Thread[readerCount + writerCount];
        boolean[] noExceptions = new boolean[readerCount + writerCount];

        // Create reader threads
        for (int i = 0; i < readerCount; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    for (int j = 0; j < 10; j++) {
                        recipeRepository.findAll();
                        Thread.sleep(1); // Small delay to increase contention
                    }
                    noExceptions[index] = true;
                } catch (Exception _) {
                    noExceptions[index] = false;
                }
            });
        }

        // Create writer threads
        for (int i = 0; i < writerCount; i++) {
            final int index = readerCount + i;
            threads[index] = new Thread(() -> {
                try {
                    for (int j = 0; j < 5; j++) {
                        Recipe recipe = new Recipe("Concurrent Recipe " + index + "-" + j, "Test");
                        recipeRepository.save(recipe);
                        Thread.sleep(2); // Small delay
                    }
                    noExceptions[index] = true;
                } catch (Exception _) {
                    noExceptions[index] = false;
                }
            });
        }

        // Execute all threads
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        // Then: No exceptions should occur
        assertThat(noExceptions)
                .as("All threads should complete without exceptions")
                .containsOnly(true);
    }


    /**
     * Lazy Loading Tests (Task 5)
     * These tests verify that lazy loading is properly implemented for ingredients and steps.
     */
    @Test
    void lazyLoading_ingredientsField_shouldUseLazyType() throws NoSuchFieldException {
        // Given: Recipe class
        Class<Recipe> recipeClass = Recipe.class;

        // When: Inspecting the ingredients field
        Field ingredientsField = recipeClass.getDeclaredField("ingredients");
        ingredientsField.setAccessible(true);

        // Then: Field type should be Lazy
        assertThat(ingredientsField.getType().getName())
                .as("Ingredients field should be of type Lazy<List<Ingredient>> for Task 5. " +
                                "Current type: %s. " +
                                "If this test fails, lazy loading is NOT implemented.",
                        ingredientsField.getType().getSimpleName())
                .isEqualTo(Lazy.class.getName());
    }

    @Test
    void lazyLoading_stepsField_shouldUseLazyType() throws NoSuchFieldException {
        // Given: Recipe class
        Class<Recipe> recipeClass = Recipe.class;

        // When: Inspecting the steps field
        Field stepsField = recipeClass.getDeclaredField("steps");
        stepsField.setAccessible(true);

        // Then: Field type should be Lazy (bonus task)
        assertThat(stepsField.getType().getName())
                .as("Steps field should be of type Lazy<List<RecipeStep>> for Task 5 bonus. " +
                                "Current type: %s. " +
                                "If this test fails, lazy loading is NOT implemented for steps.",
                        stepsField.getType().getSimpleName())
                .isEqualTo(Lazy.class.getName());
    }
}
