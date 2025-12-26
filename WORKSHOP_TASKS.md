# EclipseStore Workshop Tasks

Welcome to the EclipseStore hands-on workshop! This document guides you through practical exercises to learn object
graph persistence.

## Prerequisites

Before starting, ensure you have:

### Required

- **Java 25** installed and configured
  ```bash
  java -version  # Should show Java 25
  ```

### Optional

- **Docker & Docker Compose** - only needed if you want to try S3 storage with LocalStack
  ```bash
  docker --version
  docker compose version
  ```
  The workshop uses local filesystem storage by default, so Docker is not required.

### Environment Validation

1. Clone the repository and navigate to project root
2. Run the build to ensure dependencies are downloaded:
   ```bash
   ./gradlew build
   ```

## Quick Start

### Default: Local Filesystem Storage (Recommended)

Simply run the application - it uses local filesystem storage by default:

```bash
./gradlew bootRun
```

This stores data in a local `./storage` directory. No Docker required!

### Alternative: S3 Storage with Docker

If you want to use S3 storage with LocalStack:

1. **Start LocalStack (S3 Mock)**
   ```bash
   docker compose up -d
   ```

2. **Verify LocalStack is running**
   ```bash
   curl http://localhost:4566/_localstack/health
   ```
   You should see `"s3": "available"` in the response

3. **Run the application with S3 profile**
   ```bash
   ./gradlew bootRun --args='--spring.profiles.active=s3'
   ```

### Optional: Seed Sample Data

⚠️ **IMPORTANT**: Do not use the seed profile until you have completed Task 2 (implementing repository CRUD operations).
The seed data requires a working repository implementation to function properly.

To start with pre-populated recipes for testing (after completing Task 2):

```bash
# With default filesystem storage
./gradlew bootRun --args='--spring.profiles.active=seed'

# With S3 storage
./gradlew bootRun --args='--spring.profiles.active=s3,seed'
```

This will create 5 sample recipes with full ingredients and steps.

## Core Tasks

### Task 1: Configure DataRoot and Storage Manager

**Objective**: Wire up the EclipseStore configuration to use your DataRoot as the persistence entry point.

**Files to modify**:

- `src/main/java/com/example/eclipsestoreworkshop/config/EclipseStoreFileSystemConfig.java`
- (Optional: `src/main/java/com/example/eclipsestoreworkshop/config/EclipseStoreS3Config.java` if using S3 profile)

**What to do**:

1. Open `EclipseStoreFileSystemConfig.java` and find the `storageManager()` method
2. Look for the TODO comment around line 15
3. Instead of calling `createEmbeddedStorageManager()` with no arguments, pass a new `DataRoot()` instance
4. Find the `dataRoot()` @Bean method (has TODO comments)
5. Implement logic to:
    - Get the root object from the storage manager: `Object root = storageManager.root()`
    - Check if it's null or not a DataRoot
    - If null, create a new DataRoot, set it, and store it
    - If it exists, cast it to DataRoot
    - Return the DataRoot

**Hints**:

```java
// In storageManager() method:
return foundation.createEmbeddedStorageManager(new DataRoot());

// In dataRoot() method:
Object root = storageManager.root();
if(root ==null){
DataRoot dataRoot = new DataRoot();
    storageManager.

setRoot(dataRoot);
    storageManager.

storeRoot();
    return dataRoot;
}
    return(DataRoot)root;
```

**Note**: If you plan to use the S3 profile later, you'll need to apply the same changes to `EclipseStoreS3Config.java`.

**Verify**:

- The application should start without errors
- Check logs for EclipseStore initialization messages
- You should see a `./storage` directory created in your project root

---

### Task 2: Implement Repository CRUD Operations

**Objective**: Implement all CRUD methods in the repository using EclipseStore's explicit persistence model.

**Files to modify**:

- `src/main/java/com/example/eclipsestoreworkshop/infrastructure/EclipseStoreRecipeRepository.java`

**Key Concepts**:

- **Adding/Removing from collection**: Store the collection itself
  ```java
  dataRoot.getRecipes().add(recipe);
  storageManager.store(dataRoot.getRecipes());
  ```
- **Modifying existing entity**: Store the entity
  ```java
  recipe.setTitle("New Title");
  storageManager.store(recipe);
  ```
- **Querying**: Use Java Streams on in-memory collections
  ```java
  return dataRoot.getRecipes().stream()
      .filter(r -> r.getId().equals(id))
      .findFirst();
  ```

**Methods to implement**:

1. **`save(Recipe recipe)`**
    - Check if recipe already exists in collection
    - If new: add to collection and store the collection
    - If existing: just store the entity

2. **`findById(UUID id)`**
    - Use Stream API to filter by ID
    - Return Optional

3. **`findAll()`**
    - Return all recipes from DataRoot
    - Consider returning immutable copy: `List.copyOf()`

4. **`findByTitleContaining(String searchTerm)`**
    - Filter recipes where title contains search term (case-insensitive)
    - Return as List

5. **`deleteById(UUID id)`**
    - Use `removeIf()` on the collection
    - Store the collection after removal

6. **`count()`**
    - Return size of recipes collection

7. **`update(Recipe recipe)`** (bonus method)
    - Verify recipe exists
    - Store the entity (it's already in the collection)

**Verify**:

- All methods compile without errors
- Run the tests to verify your implementation:
  ```bash
  ./gradlew test --tests RecipeRepositoryTest
  ```
- All tests should pass if your implementation is correct
- If tests fail, review the error messages to identify what needs to be fixed

---

### Task 3: Test CRUD Operations and Verify Persistence

**Objective**: Test your repository implementation and verify data persists across application restarts.

**What to do**:

1. **Start the application**
   ```bash
   ./gradlew bootRun
   ```

2. **Create a recipe** (POST)
   ```bash
   curl -X POST http://localhost:8080/api/recipes \
     -H "Content-Type: application/json" \
     -d '{
       "title": "Test Recipe",
       "description": "A recipe to test persistence",
       "prepTimeMinutes": 10,
       "cookTimeMinutes": 15,
       "servings": 4,
       "ingredients": [
         {"name": "Ingredient 1", "quantity": "100", "unit": "g"}
       ],
       "steps": [
         {"stepNumber": 1, "description": "Do something", "durationMinutes": 5}
       ]
     }'
   ```
   **Note the ID from the response!**

3. **Get all recipes** (GET)
   ```bash
   curl http://localhost:8080/api/recipes
   ```

4. **Get recipe by ID** (GET)
   ```bash
   curl http://localhost:8080/api/recipes/{YOUR_RECIPE_ID}
   ```

5. **Search recipes** (GET)
   ```bash
   curl "http://localhost:8080/api/recipes/search?q=Test"
   ```

6. **Update recipe** (PUT)
   ```bash
   curl -X PUT http://localhost:8080/api/recipes/{YOUR_RECIPE_ID} \
     -H "Content-Type: application/json" \
     -d '{
       "title": "Updated Test Recipe",
       "description": "Updated description",
       "prepTimeMinutes": 15,
       "cookTimeMinutes": 20,
       "servings": 6,
       "ingredients": [],
       "steps": []
     }'
   ```

7. **Verify persistence**:
    - Stop the application (Ctrl+C)
    - Restart: `./gradlew bootRun`
    - Retrieve your recipe again - it should still exist!

8. **Inspect storage directory**:
   ```bash
   # On Windows (PowerShell)
   Get-ChildItem -Recurse ./storage

   # On Linux/Mac
   ls -lR ./storage
   ```
   You should see `.dat` and `.sft` files containing your persisted data.

9. **Optional - Inspect S3 bucket** (if using S3 profile):
   ```bash
   docker exec localstack-main aws --endpoint-url=http://localhost:4566 s3 ls s3://recipes-bucket/ --recursive
   ```

**Expected behavior**:

- All CRUD operations work correctly
- Data survives application restart
- Storage directory (or S3 bucket) contains serialized data files

---

### Task 4: Add Thread-Safe Concurrent Access

**Objective**: Protect your repository from concurrent modification issues using `ReadWriteLock`.

**Problem**: Multiple requests could modify the same data simultaneously, causing data corruption.

**Files to modify**:

- `src/main/java/com/example/eclipsestoreworkshop/infrastructure/EclipseStoreRecipeRepository.java`

**What to do**:

1. **Add required imports**:
   ```java
   import java.util.concurrent.locks.ReadWriteLock;
   import java.util.concurrent.locks.ReentrantReadWriteLock;
   ```

2. **Add a ReadWriteLock field**:
   ```java
   private final ReadWriteLock lock = new ReentrantReadWriteLock();
   ```

3. **Protect read operations** (findById, findAll, findByTitleContaining, count):
   ```java
   @Override
   public Optional<Recipe> findById(UUID id) {
       lock.readLock().lock();
       try {
           return findByIdInternal(id);
       } finally {
           lock.readLock().unlock();
       }
   }
   ```

4. **Create internal helper method** (to avoid deadlocks when calling findById from save):
   ```java
   /**
    * Internal method for finding by ID without acquiring lock.
    * Used when lock is already held by calling method.
    */
   private Optional<Recipe> findByIdInternal(UUID id) {
       return dataRoot.getRecipes().stream()
               .filter(recipe -> recipe.getId().equals(id))
               .findFirst();
   }
   ```

5. **Protect write operations** (save, deleteById):
   ```java
   @Override
   public Recipe save(Recipe recipe) {
       lock.writeLock().lock();
       try {
           Optional<Recipe> existing = findByIdInternal(recipe.getId());
           if (existing.isEmpty()) {
               dataRoot.getRecipes().add(recipe);
               storageManager.store(dataRoot.getRecipes());
           } else {
               storageManager.store(recipe);
           }
           return recipe;
       } finally {
           lock.writeLock().unlock();
       }
   }
   ```

**Why ReadWriteLock?**

- Multiple threads can read simultaneously (readLock)
- Only one thread can write at a time (writeLock)
- Write lock blocks all readers and other writers
- Better performance than synchronized for read-heavy workloads

**Verify with automated tests**:

Run the concurrency tests to verify your ReadWriteLock implementation:

```bash
# Run all repository tests (including concurrency tests)
./gradlew test --tests RecipeRepositoryTest

# Run only concurrency tests
./gradlew test --tests RecipeRepositoryTest.concurrent*
```

**All concurrency tests should pass** if your ReadWriteLock implementation is correct.

**Expected behavior**:

- No ConcurrentModificationException
- All recipes are created successfully
- Data remains consistent

---

### Task 5: Implement Lazy References for Performance

**Objective**: Optimize memory usage and loading performance using `Lazy<T>` references.

**Background**: Loading all ingredients for every recipe can be wasteful. Lazy references load data only when accessed.

**Files to modify**:

- `src/main/java/com/example/eclipsestoreworkshop/domain/Recipe.java`

**What to do**:

1. **Import Lazy type**:
   ```java
   import org.eclipse.store.reference.Lazy;
   ```

2. **Change ingredients field**:
   ```java
   // Old:
   private List<Ingredient> ingredients;

   // New:
   private Lazy<List<Ingredient>> ingredients;
   ```

3. **Update constructor**:
   ```java
   public Recipe() {
       // ...
       this.ingredients = Lazy.Reference(new ArrayList<>());
   }
   ```

4. **Update getter**:
   ```java
   public List<Ingredient> getIngredients() {
       return ingredients.get();  // Forces loading if not loaded
   }
   ```

5. **Update setter**:
   ```java
   public void setIngredients(List<Ingredient> ingredients) {
       this.ingredients = Lazy.Reference(ingredients);
       this.modifiedAt = Instant.now();
   }
   ```

6. **Update addIngredient**:
   ```java
   public void addIngredient(Ingredient ingredient) {
       this.ingredients.get().add(ingredient);
       this.modifiedAt = Instant.now();
   }
   ```

**When to use Lazy vs Eager**:

- **Lazy**: Large collections, rarely accessed data, optional relationships
- **Eager**: Small collections, frequently accessed data, required relationships

**Verify**:

- Application compiles and runs
- CRUD operations still work
- Ingredients load correctly when accessed

**Bonus**: Try lazy loading for steps too!

---

### Task 6: Add Custom Indexing for Fast Lookups

**Objective**: Optimize findById from O(n) to O(1) using a Map-based index.

**Background**: Searching a list requires iterating all items. A Map provides instant lookups by key.

**Files to modify**:

- `src/main/java/com/example/eclipsestoreworkshop/storage/DataRoot.java`
- `src/main/java/com/example/eclipsestoreworkshop/infrastructure/EclipseStoreRecipeRepository.java`

**What to do**:

1. **Add index to DataRoot**:
   ```java
   private final Map<UUID, Recipe> recipeIndex = new HashMap<>();

   public Map<UUID, Recipe> getRecipeIndex() {
       return recipeIndex;
   }
   ```

2. **Update save() method** in repository:
   ```java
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
               dataRoot.getRecipeIndex().put(recipe.getId(), recipe);
               storageManager.store(recipe);
           }

           return recipe;
       } finally {
           lock.writeLock().unlock();
       }
   }
   ```

3. **Optimize findById()**:
   ```java
   @Override
   public Optional<Recipe> findById(UUID id) {
       lock.readLock().lock();
       try {
           return Optional.ofNullable(dataRoot.getRecipeIndex().get(id));
       } finally {
           lock.readLock().unlock();
       }
   }
   ```

4. **Update deleteById()**:
   ```java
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
   ```

**Benefits**:

- Instant lookups by ID
- Better scalability with large datasets
- Common pattern in EclipseStore applications

**Verify**:

- Test findById performance with many recipes
- Ensure index stays synchronized with list

---

## Take-Home / Advanced Tasks

These tasks are for further exploration after the workshop.

### Task 7: Implement Optimistic Locking

Add a version field to Recipe entity:

```java
private long version = 0;
```

Update operations should increment version and check for conflicts:

```java
if(existing.getVersion() !=updated.

getVersion()){
    throw new

OptimisticLockException("Recipe was modified by another user");
}
    existing.

setVersion(existing.getVersion() +1);
```

### Task 8: Configure Storage Housekeeping

Prevent storage bloat with automatic garbage collection:

```java
// In your config class
foundation.setHousekeepingController(
    foundation.createHousekeepingController()
        .

setHousekeepingInterval(Duration.ofMinutes(5))
    .

setHousekeepingTimeBudget(Duration.ofSeconds(10))
    );
```

### Task 9: Create Custom Type Handlers

Handle schema evolution or custom serialization:

```java
class RecipeTypeHandler implements PersistenceTypeHandler<Binary, Recipe> {
    @Override
    public void store(Binary medium, Recipe instance) {
        // Custom serialization logic
    }

    @Override
    public Recipe create(Binary medium, PersistenceLoadHandler handler) {
        // Custom deserialization logic
    }
}
```

### Task 10: Implement Storage Channels

Enable parallel processing:

```java
StorageChannel channel = storageManager.createStorageChannel();
// Use channel for concurrent writes to different object graphs
channel.

store(separateObjectGraph);
```

### Task 11: Add Entity Graph Navigation

Handle circular references and bidirectional relationships:

```java
// Recipe ↔ Product bidirectional relationship
class Product {
    private List<Recipe> recipes;  // Back-reference
}
```

EclipseStore handles this naturally without special annotations!

### Task 12: Implement Backup and Restore

Create point-in-time snapshots:

```java
// Backup
storageManager.issueFullBackup(
    StorageFileProvider.New(Paths.get("./backup")),
    PersistenceTypeDictionaryExporter.

Supplier()
);

// Restore
// Copy backup files to storage directory before starting
```

### Task 13: Add Storage Event Listeners

Audit changes and trigger side effects:

```java
foundation.setEntityCacheEvaluator(entity ->{
    if(entity instanceof Recipe){
    log.

info("Recipe accessed: {}",((Recipe) entity).

getId());
    }
    return true;
    });
```

### Task 14: Explore Storage Statistics

Monitor performance and storage metrics:

```java
StorageStatistics stats = storageManager.createStatistics();
log.

info("Object count: {}",stats.objectCount());
    log.

info("File size: {} bytes",stats.fileSize());
    log.

info("Memory usage: {} bytes",stats.memoryUsage());
```

## Explore solution branches:

- `task-1-solution`: DataRoot configuration
- `task-2-solution`: Repository CRUD implementation
- `task-4-solution`: ReadWriteLock added
- `task-5-solution`: Lazy references
- `task-6-solution`: Custom indexing

## Resources

- [EclipseStore Documentation](https://docs.eclipsestore.io/)
- [EclipseStore GitHub Examples](https://github.com/eclipse-store/store/tree/main/examples)

## Feedback

Please share your workshop experience! What worked well? What could be improved?
