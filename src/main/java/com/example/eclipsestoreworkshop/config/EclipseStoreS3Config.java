package com.example.eclipsestoreworkshop.config;

import java.net.URI;

import org.eclipse.serializer.afs.types.ADirectory;
import org.eclipse.store.afs.aws.s3.types.S3Connector;
import org.eclipse.store.afs.blobstore.types.BlobStoreFileSystem;
import org.eclipse.store.storage.embedded.types.EmbeddedStorage;
import org.eclipse.store.storage.embedded.types.EmbeddedStorageManager;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import com.example.eclipsestoreworkshop.storage.DataRoot;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(EclipseStoreConfigurationProperties.class)
@Profile("s3")
class EclipseStoreS3Config {

    @Bean
    S3Client s3Client(EclipseStoreConfigurationProperties properties) {
        return S3Client.builder()
                .region(Region.of(properties.region()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(properties.accessKeyId(), properties.secretAccessKey())
                ))
                .endpointOverride(URI.create(properties.s3Endpoint()))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .build())
                .build();
    }

    @Bean
    EmbeddedStorageManager storageManager(S3Client s3Client, EclipseStoreConfigurationProperties properties) {
        S3Connector s3Connector = S3Connector.Caching(s3Client);
        BlobStoreFileSystem fileSystem = BlobStoreFileSystem.New(s3Connector);
        ADirectory storageDirectory = fileSystem.ensureDirectoryPath(properties.bucketName());
        EmbeddedStorageManager storageManager = EmbeddedStorage.Foundation(storageDirectory)
                .createEmbeddedStorageManager();

        storageManager.start();
        return storageManager;
    }


    @Bean
    DataRoot dataRoot(EmbeddedStorageManager storageManager) {
        // TODO: Task 1 - Retrieve DataRoot from storage manager
        Object root = storageManager.root();
        if (root instanceof DataRoot dataRoot) {
            return dataRoot;
        }
        DataRoot newRoot = new DataRoot();
        storageManager.setRoot(newRoot);
        storageManager.storeRoot();
        return newRoot;
//        return new DataRoot(); // Placeholder - will fail to persist data until Task 1 is complete
    }
}
