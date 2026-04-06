package com.example.github.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    private final GitHubProperties gitHubProperties;

    public WebClientConfig(GitHubProperties gitHubProperties) {
        this.gitHubProperties = gitHubProperties;
    }

    @Bean
    public WebClient gitHubWebClient() {
        WebClient.Builder builder = WebClient.builder()
                .baseUrl(gitHubProperties.getApiUrl())
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github.v3+json");

        if (gitHubProperties.getToken() != null && !gitHubProperties.getToken().isEmpty()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + gitHubProperties.getToken());
        }

        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .build();

        return builder.exchangeStrategies(strategies).build();
    }
}
