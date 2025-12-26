package com.example.eclipsestoreworkshop.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.eclipse.store.storage.embedded.types.EmbeddedStorageManager;
import org.springframework.stereotype.Repository;

import com.example.eclipsestoreworkshop.domain.Product;
import com.example.eclipsestoreworkshop.storage.DataRoot;
import com.example.eclipsestoreworkshop.storage.ProductRepository;

@Repository
public class EclipseStoreProductRepository implements ProductRepository {

    private final EmbeddedStorageManager storageManager;
    private final DataRoot dataRoot;

    public EclipseStoreProductRepository(EmbeddedStorageManager storageManager, DataRoot dataRoot) {
        this.storageManager = storageManager;
        this.dataRoot = dataRoot;
    }

    @Override
    public Product save(Product product) {
        boolean exists = dataRoot.getProducts().stream()
                .anyMatch(p -> p.getId().equals(product.getId()));
        if (!exists) {
            dataRoot.getProducts().add(product);
            storageManager.store(dataRoot.getProducts());
        } else {
            storageManager.store(product);
        }
        return product;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return dataRoot.getProducts().stream()
                .filter(product -> product.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(dataRoot.getProducts());
    }

    @Override
    public List<Product> findByNameContaining(String name) {
        return dataRoot.getProducts().stream()
                .filter(product -> product.getName().toLowerCase()
                        .contains(name.toLowerCase()))
                .toList();
    }

    @Override
    public List<Product> findByCategory(String category) {
        return dataRoot.getProducts().stream()
                .filter(product -> product.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        dataRoot.getProducts().removeIf(product -> product.getId().equals(id));
        storageManager.store(dataRoot.getProducts());
    }

    @Override
    public long count() {
        return dataRoot.getProducts().size();
    }
}
