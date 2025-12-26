package com.example.eclipsestoreworkshop.config;

import org.eclipse.store.storage.embedded.types.EmbeddedStorageManager;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.example.eclipsestoreworkshop.storage.DataRoot;

@Configuration(proxyBeanMethods = false)
@Profile("!s3")
@EnableConfigurationProperties(EclipseStoreConfigurationProperties.class)
class EclipseStoreFileSystemConfig {

    @Bean
    EmbeddedStorageManager storageManager(EclipseStoreConfigurationProperties properties) {
        // TODO: Task 1 - Create and configure the EmbeddedStorageManager
//        EmbeddedStorageManager storageManager;
//        storageManager = EmbeddedStorage.Foundation(Path.of(properties.storageDirectory()))
//                .createEmbeddedStorageManager();
//        storageManager.start();
//        return storageManager;
        return null;
    }

    @Bean
    DataRoot dataRoot(EmbeddedStorageManager storageManager) {
        // TODO: Task 1 - Implement DataRoot retrieval and initialization
//        Object root = storageManager.root();
//        if (root instanceof DataRoot dataRoot) {
//            return dataRoot;
//        }
//        DataRoot newRoot = new DataRoot();
//        storageManager.setRoot(newRoot);
//        storageManager.storeRoot();
//        return newRoot;
        return null;
    }
}
