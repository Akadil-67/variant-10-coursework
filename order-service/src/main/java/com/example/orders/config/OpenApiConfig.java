package com.example.orders.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@org.springframework.scheduling.annotation.EnableScheduling
public class OpenApiConfig {

    @Bean
    GroupedOpenApi apiV1() {
        return GroupedOpenApi.builder().group("v1").pathsToMatch("/api/v1/**").build();
    }

    @Bean
    GroupedOpenApi apiV2() {
        return GroupedOpenApi.builder().group("v2").pathsToMatch("/api/v2/**").build();
    }

    @Bean
    GroupedOpenApi apiV3() {
        return GroupedOpenApi.builder().group("v3").pathsToMatch("/api/v3/**").build();
    }
}
