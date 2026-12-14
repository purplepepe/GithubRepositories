package com.maksles.githubrepositories.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// deklaratywny klient - Feign sam wygeneruje implementację wysyłającą zapytania HTTP
@FeignClient(name = "github", configuration = GithubClientConfig.class,
        fallbackFactory = GithubClientFallbackFactory.class)
public interface GithubClient {

    // GET https://api.github.com/repos/{owner}/{repo}
    @GetMapping("/repos/{owner}/{repo}")
    GithubRepositoryDto getRepository(@PathVariable("owner") String owner,
                                      @PathVariable("repo") String repositoryName);
}