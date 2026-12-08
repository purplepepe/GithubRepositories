package com.maksles.githubrepositories.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.maksles.githubrepositories.exception.RepositoryNotFoundException;
import feign.RetryableException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// WireMock udaje GitHuba, dzięki czemu możemy wymusić odpowiedź 503
@SpringBootTest
class GithubClientRetryTest {

    private static final String REPOSITORY_URL = "/repos/octocat/Hello-World";

    private static final WireMockServer wireMock = new WireMockServer(options().dynamicPort());

    @Autowired
    private GithubClient githubClient;

    @BeforeAll
    static void startWireMock() {
        wireMock.start();
    }

    @AfterAll
    static void stopWireMock() {
        wireMock.stop();
    }

    @BeforeEach
    void resetWireMock() {
        wireMock.resetAll();   // każdy test zaczyna z czystymi stubami i licznikiem zapytań
    }

    // klient Feign woła WireMocka zamiast prawdziwego GitHuba; baza w pamięci, żeby nie ruszać ./data
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("github.api.url", wireMock::baseUrl);
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb");
    }

    @Test
    void shouldRetryThreeTimesWhenGithubReturns503() {
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL))
                .willReturn(aResponse().withStatus(503)));

        assertThatThrownBy(() -> githubClient.getRepository("octocat", "Hello-World"))
                .isInstanceOf(RetryableException.class);

        // 3 próby = github.retry.max-attempts
        wireMock.verify(3, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }

    @Test
    void shouldReturnRepositoryWhenGithubRecoversAfter503() {
        // scenariusz: pierwsze zapytanie dostaje 503, drugie już 200
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL)).inScenario("recovery")
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("recovered"));
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL)).inScenario("recovery")
                .whenScenarioStateIs("recovered")
                .willReturn(okJson("""
                        {
                          "full_name": "octocat/Hello-World",
                          "description": "My first repository on GitHub!",
                          "clone_url": "https://github.com/octocat/Hello-World.git",
                          "stargazers_count": 10,
                          "created_at": "2011-01-26T19:01:12Z"
                        }
                        """)));

        GithubRepositoryDto repository = githubClient.getRepository("octocat", "Hello-World");

        assertThat(repository.fullName()).isEqualTo("octocat/Hello-World");
        wireMock.verify(2, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }

    @Test
    void shouldNotRetryWhenGithubReturns404() {
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL))
                .willReturn(aResponse().withStatus(404)));

        assertThatThrownBy(() -> githubClient.getRepository("octocat", "Hello-World"))
                .isInstanceOf(RepositoryNotFoundException.class);

        // 404 nie jest ponawiane - tylko jedno zapytanie
        wireMock.verify(1, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }

    @Test
    void shouldNotRetryWhenGithubReturns500() {
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL))
                .willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> githubClient.getRepository("octocat", "Hello-World"))
                .isNotInstanceOf(RetryableException.class);

        // 500 to nie 503 - bez ponawiania
        wireMock.verify(1, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }
}