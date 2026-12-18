package com.example.library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sts.StsClient;

@Configuration
public class AwsConfig {

    private final Region region =
            Region.of(System.getenv().getOrDefault("AWS_REGION", "ap-southeast-2"));

    @Bean
    public S3Client s3Client() {
        return S3Client.builder().region(region).build();
    }

    @Bean
    public StsClient stsClient() {
        return StsClient.builder().region(region).build();
    }
}