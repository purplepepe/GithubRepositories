package com.maksles.githubrepositories.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.maksles.githubrepositories.exception.GithubUnavailableException;
import com.maksles.githubrepositories.exception.RepositoryNotFoundException;
import com.maksles.githubrepositories.model.RepositoryDetails;
import com.maksles.githubrepositories.repository.RepositoryDetailsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// testy klienta Feign, WireMock udaje GitHuba, więc sami ustawiamy jego odpowiedzi
// NONE - testujemy tylko klienta wychodzącego, serwer HTTP aplikacji nie jest potrzebny
// baza w pamięci, żeby test nie ruszał pliku ./data
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@EnableWireMock(@ConfigureWireMock(
        name = "github",
        filesUnderClasspath = "wiremock/github",
        baseUrlProperties = "spring.cloud.openfeign.client.config.github.url"))
class GithubClientTest {

    private static final String REPOSITORY_URL = "/repos/octocat/Hello-World";
    private static final String REPOSITORY_BODY_FILE = "repos/hello-world.json";

    // serwer uruchomiony przez @EnableWireMock - nazwa jak w @ConfigureWireMock
    @InjectWireMock("github")
    private WireMockServer wireMock;

    @Autowired
    private GithubClient githubClient;

    @Autowired
    private RepositoryDetailsRepository repositoryDetailsRepository;

    @BeforeEach
    void setUp() {
        wireMock.resetAll(); // każdy test zaczyna się z czystymi stubami i licznikiem zapytań
        repositoryDetailsRepository.deleteAll(); // pusta baza z której korzysta fallback
    }

    // przypadek pozytywny: GitHub od razu odpowiada 200
    @Test
    void shouldReturnRepositoryWhenGithubRespondsOk() {
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL))
                .willReturn(okRepositoryResponse()));

        GithubRepositoryDto repository = githubClient.getRepository("octocat", "Hello-World");

        assertThat(repository.fullName()).isEqualTo("octocat/Hello-World");
        assertThat(repository.description()).isEqualTo("My first repository on GitHub!");
        assertThat(repository.cloneUrl()).isEqualTo("https://github.com/octocat/Hello-World.git");
        assertThat(repository.stargazersCount()).isEqualTo(10);
        assertThat(repository.createdAt()).isEqualTo(Instant.parse("2011-01-26T19:01:12Z"));
        // sukces za pierwszym razem - bez ponawiania
        wireMock.verify(1, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }

    // retry: dwa razy 503, ostatnia trzecia próba się udaje - fallback niepotrzebny
    @Test
    void shouldReturnRepositoryWhenLastTrySucceeds() {
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL)).inScenario("retry")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second-attempt"));
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL)).inScenario("retry")
                .whenScenarioStateIs("second-attempt")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("third-attempt"));
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL)).inScenario("retry")
                .whenScenarioStateIs("third-attempt")
                .willReturn(okRepositoryResponse()));

        GithubRepositoryDto repository = githubClient.getRepository("octocat", "Hello-World");

        assertThat(repository.description()).isEqualTo("My first repository on GitHub!");
        // 2 nieudane próby + 1 udana
        wireMock.verify(3, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }

    // fallback: Github ciągle 503, po wyczerpaniu retry dostajemy dane z lokalnej bazy
    @Test
    void shouldReturnLocalRepositoryWhenGithubIsUnavailable() {
        repositoryDetailsRepository.save(RepositoryDetails.create(new GithubRepositoryDto(
                "octocat/Hello-World", "Saved locally", "https://github.com/octocat/Hello-World.git",
                5, Instant.parse("2011-01-26T19:01:12Z"))));
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL))
                .willReturn(aResponse().withStatus(503)));

        GithubRepositoryDto repository = githubClient.getRepository("octocat", "Hello-World");

        // inny opis i liczba gwiazdek niż w JSON-ie dowód że dane są z bazy, a nie z Githuba
        assertThat(repository.description()).isEqualTo("Saved locally");
        assertThat(repository.stargazersCount()).isEqualTo(5);
        // fallback uruchamia się dopiero po wszystkich 3 próbach
        wireMock.verify(3, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }

    // fallback: Github ciągle 503 a w bazie nic nie ma - czytelny błąd zamiast Retry
    @Test
    void shouldThrowGithubUnavailableExceptionWhenGithubIsDownAndRepositoryIsNotSaved() {
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL))
                .willReturn(aResponse().withStatus(503)));

        assertThatThrownBy(() -> githubClient.getRepository("octocat", "Hello-World"))
                .isInstanceOf(GithubUnavailableException.class);

        // 3 próby = github.retry.max-attempts liczba obejmuje pierwsze wywołanie
        wireMock.verify(3, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }

    // 500 to nie 503 - bez ponawiania, od razu fallback
    @Test
    void shouldUseFallbackWithoutRetryWhenGithubReturns500() {
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL))
                .willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> githubClient.getRepository("octocat", "Hello-World"))
                .isInstanceOf(GithubUnavailableException.class);

        wireMock.verify(1, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }

    // 404 nie jest ponawiane ani podmieniane przez fallback - repo nie istnieje
    @Test
    void shouldNotUseFallbackWhenGithubReturns404() {
        wireMock.stubFor(get(urlEqualTo(REPOSITORY_URL))
                .willReturn(aResponse().withStatus(404)));

        assertThatThrownBy(() -> githubClient.getRepository("octocat", "Hello-World"))
                .isInstanceOf(RepositoryNotFoundException.class);

        wireMock.verify(1, getRequestedFor(urlEqualTo(REPOSITORY_URL)));
    }

    // odpowiedź 200 z treścią pliku __files/repos/hello-world.json
    private static ResponseDefinitionBuilder okRepositoryResponse() {
        return aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBodyFile(REPOSITORY_BODY_FILE);
    }
}