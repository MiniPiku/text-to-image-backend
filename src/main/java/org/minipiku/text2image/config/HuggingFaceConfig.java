package org.minipiku.text2image.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class HuggingFaceConfig {

    @Value("${huggingface.api.token}")
    private String apiToken;

    @Value("${huggingface.model}")
    private String model;

    @Value("${huggingface.endpoint}")
    private String endpoint;

    @Bean
    public WebClient huggingFaceWebClient() {
        // Increase buffer size to handle large image responses (e.g. 16 MB)
        int maxInMemorySize = 16 * 1024 * 1024;

        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(maxInMemorySize))
                .build();

        return WebClient.builder()
                .baseUrl(endpoint)
                .exchangeStrategies(strategies)
                .defaultHeader("Authorization", "Bearer " + apiToken)
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("Accept", "image/png")
                .build();
    }
}


