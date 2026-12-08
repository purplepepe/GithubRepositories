package com.maksles.githubrepositories.client;

import feign.RequestInterceptor;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

// konfiguracja tylko dla GithubClient (podpięta przez configuration = ... w @FeignClient)
// celowo bez @Configuration - inaczej ustawienia obejmą wszystkich klientów Feign
public class GithubClientConfig {

    //decyduje które błędy są ponawiane
    @Bean
    public ErrorDecoder githubErrorDecoder() {
        return new GithubErrorDecoder();
    }

    // maks. 3 próby, odstęp od 100 ms rosnący do 1 s
    @Bean
    public Retryer githubRetryer(@Value("${github.retry.period}") long period,
                                 @Value("${github.retry.max-period}") long maxPeriod,
                                 @Value("${github.retry.max-attempts}") int maxAttempts) {
        return new Retryer.Default(period, maxPeriod, maxAttempts);
    }

    // nagłówki zalecane przez dokumentację GitHuba + token, jeśli jest ustawiony
    @Bean
    public RequestInterceptor githubHeadersInterceptor(@Value("${github.api.token}") String token) {
        return template -> {
            template.header("Accept", "application/vnd.github+json");
            template.header("X-GitHub-Api-Version", "2022-11-28");
            if (!token.isBlank()) {
                template.header("Authorization", "Bearer " + token);
            }
        };
    }
}