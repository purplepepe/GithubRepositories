package com.maksles.githubrepositories.client;

import com.maksles.githubrepositories.exception.GithubUnavailableException;
import com.maksles.githubrepositories.exception.RepositoryNotFoundException;
import com.maksles.githubrepositories.mapper.RepositoryMapper;
import com.maksles.githubrepositories.repository.RepositoryDetailsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubClientFallbackFactory implements FallbackFactory<GithubClient> {

    private final RepositoryDetailsRepository repositoryDetailsRepository;
    private final RepositoryMapper repositoryMapper;

    @Override
    public GithubClient create(Throwable cause) {
        return new GithubClient() {
            @Override
            public GithubRepositoryDto getRepository(String owner, String repositoryName) {
                // 404 to poprawna odpowiedź GitHuba a nie awaria - nie podmieniamy jej danymi z bazy
                if (cause instanceof RepositoryNotFoundException notFoundException) {
                    throw notFoundException;
                }
                log.warn("GitHub call failed, falling back to local database: {}", cause.toString());
                return findLocalRepositoryOrThrow(owner + "/" + repositoryName, cause);
            }
        };
    }

    // ostatnio zapisane dane z bazy, a gdy ich brak czytelny błąd 503
    private GithubRepositoryDto findLocalRepositoryOrThrow(String fullName, Throwable cause) {
        return repositoryDetailsRepository.findByFullNameIgnoreCase(fullName)
                .map(repositoryMapper::toGithubDto)
                .orElseThrow(() -> new GithubUnavailableException(fullName, cause));
    }
}
