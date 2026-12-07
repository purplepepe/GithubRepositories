package com.maksles.githubrepositories.service;

import com.maksles.githubrepositories.client.GithubClient;
import com.maksles.githubrepositories.client.GithubRepositoryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RepositoryService {

    private final GithubClient githubClient;

    // błędy (404, limit, niedostępność) obsługuje GithubErrorDecoder
    public GithubRepositoryDto getRepository(String owner, String repositoryName) {
        return githubClient.getRepository(owner, repositoryName);
    }
}