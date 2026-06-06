package com.kinesis.demo.config;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.kinesis.KinesisClient;

@Configuration
public class KinesisConfig {

    @Value("${aws.kinesis.endpoint}")
    private String endpoint;

    @Value("${aws.region}")
    private String region;

    @Bean
    public KinesisClient kinesisClient() {
        return KinesisClient.builder()
                .endpointOverride(URI.create(endpoint)) // Redirects SDK traffic to LocalStack
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("mock-access-key", "mock-secret-key") // Dummy values required by SDK
                ))
                .build();
    }
}

