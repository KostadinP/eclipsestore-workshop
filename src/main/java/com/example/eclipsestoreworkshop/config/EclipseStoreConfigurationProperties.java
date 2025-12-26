package com.example.eclipsestoreworkshop.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "eclipsestore")
@Validated
record EclipseStoreConfigurationProperties(
        String bucketName,
        String region,
        String accessKeyId,
        String secretAccessKey,
        String s3Endpoint,
        @DefaultValue("./storage") String storageDirectory
) {
}
