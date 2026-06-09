package com.voterreview.sir.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(SirProperties.class)
public class ApplicationConfiguration {

    @Bean
    RestClient deathRegistryRestClient(RestClient.Builder builder) {
        return builder.build();
    }
    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

}
