package com.example.eclipsestoreworkshop.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.example.eclipsestoreworkshop.domain.Ingredient;
import com.example.eclipsestoreworkshop.domain.Product;
import com.example.eclipsestoreworkshop.domain.Recipe;
import com.example.eclipsestoreworkshop.domain.RecipeStep;
import com.example.eclipsestoreworkshop.storage.DataRoot;
import com.example.eclipsestoreworkshop.storage.ProductRepository;
import com.example.eclipsestoreworkshop.storage.RecipeRepository;

/**
 * Optional data seeder for quick testing.
 * Enable with: ./gradlew bootRun --args='--spring.profiles.active=seed'
 * or combine with filesystem: ./gradlew bootRun --args='--spring.profiles.active=filesystem,seed'
 */
@Component
@Profile("seed")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RecipeRepository recipeRepository;
    private final ProductRepository productRepository;
    private final DataRoot dataRoot;

    public DataSeeder(RecipeRepository recipeRepository, ProductRepository productRepository, DataRoot dataRoot) {
        this.recipeRepository = recipeRepository;
        this.productRepository = productRepository;
        this.dataRoot = dataRoot;
    }

    @Override
    public void run(String... args) {
        if (!dataRoot.getRecipes().isEmpty()) {
            log.info("Data already exists, skipping seed");
            return;
        }

        log.info("Starting data seed...");

        // Create sample products
        Product pastaProduct = new Product("Spaghetti", "Barilla", "Pasta");
        Product chocolateProduct = new Product("Dark Chocolate", "Lindt", "Baking");
        Product saladProduct = new Product("Caesar Dressing", "Newman's Own", "Condiments");

        productRepository.save(pastaProduct);
        productRepository.save(chocolateProduct);
        productRepository.save(saladProduct);

        log.info("Seeded 3 products");

        // Recipe 1: Spaghetti Carbonara
        Recipe carbonara = new Recipe("Spaghetti Carbonara", "Classic Italian pasta dish with eggs, cheese, and " +
                                                             "pancetta");
        carbonara.setPrepTimeMinutes(10);
        carbonara.setCookTimeMinutes(20);
        carbonara.setServings(4);
        carbonara.setProduct(pastaProduct);

        carbonara.addIngredient(new Ingredient("Spaghetti", "400", "g"));
        carbonara.addIngredient(new Ingredient("Pancetta", "200", "g"));
        carbonara.addIngredient(new Ingredient("Eggs", "4", "whole"));
        carbonara.addIngredient(new Ingredient("Pecorino Romano", "100", "g"));
        carbonara.addIngredient(new Ingredient("Black Pepper", "to taste", ""));

        carbonara.addStep(new RecipeStep(1, "Bring a large pot of salted water to boil", 5));
        carbonara.addStep(new RecipeStep(2, "Cook spaghetti according to package directions", 10));
        carbonara.addStep(new RecipeStep(3, "Meanwhile, cook pancetta in a large pan until crispy", 8));
        carbonara.addStep(new RecipeStep(4, "Mix eggs and grated cheese in a bowl", 2));
        carbonara.addStep(new RecipeStep(5, "Drain pasta, toss with pancetta, remove from heat, and stir in egg " +
                                            "mixture", 5));

        recipeRepository.save(carbonara);

        // Recipe 2: Chocolate Cake
        Recipe chocolateCake = new Recipe("Rich Chocolate Cake", "Decadent chocolate layer cake with ganache frosting");
        chocolateCake.setPrepTimeMinutes(25);
        chocolateCake.setCookTimeMinutes(35);
        chocolateCake.setServings(12);
        chocolateCake.setProduct(chocolateProduct);

        chocolateCake.addIngredient(new Ingredient("All-purpose flour", "2", "cups"));
        chocolateCake.addIngredient(new Ingredient("Cocoa powder", "3/4", "cup"));
        chocolateCake.addIngredient(new Ingredient("Sugar", "2", "cups"));
        chocolateCake.addIngredient(new Ingredient("Eggs", "3", "whole"));
        chocolateCake.addIngredient(new Ingredient("Butter", "1", "cup"));
        chocolateCake.addIngredient(new Ingredient("Vanilla extract", "2", "tsp"));

        chocolateCake.addStep(new RecipeStep(1, "Preheat oven to 350°F (175°C). Grease and flour two 9-inch round " +
                                                "pans", 5));
        chocolateCake.addStep(new RecipeStep(2, "Mix dry ingredients in a large bowl", 3));
        chocolateCake.addStep(new RecipeStep(3, "Beat butter and sugar until fluffy, add eggs one at a time", 7));
        chocolateCake.addStep(new RecipeStep(4, "Alternately add dry ingredients and milk to butter mixture", 5));
        chocolateCake.addStep(new RecipeStep(5, "Divide batter between pans and bake for 30-35 minutes", 35));
        chocolateCake.addStep(new RecipeStep(6, "Cool completely before frosting", 30));

        recipeRepository.save(chocolateCake);

        // Recipe 3: Caesar Salad
        Recipe caesarSalad = new Recipe("Caesar Salad", "Crisp romaine lettuce with Caesar dressing and parmesan");
        caesarSalad.setPrepTimeMinutes(15);
        caesarSalad.setCookTimeMinutes(0);
        caesarSalad.setServings(4);
        caesarSalad.setProduct(saladProduct);

        caesarSalad.addIngredient(new Ingredient("Romaine lettuce", "2", "heads"));
        caesarSalad.addIngredient(new Ingredient("Caesar dressing", "1/2", "cup"));
        caesarSalad.addIngredient(new Ingredient("Parmesan cheese", "1/2", "cup"));
        caesarSalad.addIngredient(new Ingredient("Croutons", "1", "cup"));
        caesarSalad.addIngredient(new Ingredient("Lemon", "1", "whole"));

        caesarSalad.addStep(new RecipeStep(1, "Wash and dry romaine lettuce, tear into bite-sized pieces", 5));
        caesarSalad.addStep(new RecipeStep(2, "Add lettuce to a large bowl", 2));
        caesarSalad.addStep(new RecipeStep(3, "Drizzle with Caesar dressing and toss to coat", 3));
        caesarSalad.addStep(new RecipeStep(4, "Top with shaved parmesan and croutons", 2));
        caesarSalad.addStep(new RecipeStep(5, "Squeeze fresh lemon juice over top and serve immediately", 3));

        recipeRepository.save(caesarSalad);

        // Recipe 4: Simple Breakfast Toast
        Recipe breakfastToast = new Recipe("Avocado Toast", "Quick and healthy breakfast option");
        breakfastToast.setPrepTimeMinutes(5);
        breakfastToast.setCookTimeMinutes(3);
        breakfastToast.setServings(2);

        breakfastToast.addIngredient(new Ingredient("Whole grain bread", "4", "slices"));
        breakfastToast.addIngredient(new Ingredient("Avocado", "2", "whole"));
        breakfastToast.addIngredient(new Ingredient("Lemon juice", "1", "tbsp"));

        breakfastToast.addStep(new RecipeStep(1, "Toast bread to desired crispness", 3));
        breakfastToast.addStep(new RecipeStep(2, "Mash avocados with lemon juice and season with salt and pepper", 3));
        breakfastToast.addStep(new RecipeStep(3, "Spread avocado mixture on toasted bread and serve", 2));

        recipeRepository.save(breakfastToast);

        // Recipe 5: Quick Pasta
        Recipe quickPasta = new Recipe("Garlic Butter Pasta", "Simple and flavorful pasta dish");
        quickPasta.setPrepTimeMinutes(5);
        quickPasta.setCookTimeMinutes(12);
        quickPasta.setServings(3);

        quickPasta.addIngredient(new Ingredient("Pasta", "300", "g"));
        quickPasta.addIngredient(new Ingredient("Butter", "4", "tbsp"));
        quickPasta.addIngredient(new Ingredient("Garlic", "4", "cloves"));

        quickPasta.addStep(new RecipeStep(1, "Cook pasta according to package directions", 10));
        quickPasta.addStep(new RecipeStep(2, "Melt butter in a pan and sauté minced garlic until fragrant", 3));
        quickPasta.addStep(new RecipeStep(3, "Toss drained pasta with garlic butter and serve", 2));

        recipeRepository.save(quickPasta);

        log.info("Seeded 5 recipes with full ingredients and steps");
    }
}

