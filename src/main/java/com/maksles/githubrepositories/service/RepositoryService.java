package com.maksles.githubrepositories.service;

import com.maksles.githubrepositories.client.GithubClient;
import com.maksles.githubrepositories.client.GithubRepositoryDto;
import com.maksles.githubrepositories.exception.LocalRepositoryNotFoundException;
import com.maksles.githubrepositories.exception.RepositoryAlreadySavedException;
import com.maksles.githubrepositories.model.RepositoryDetails;
import com.maksles.githubrepositories.repository.RepositoryDetailsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RepositoryService {

    private final GithubClient githubClient;
    private final RepositoryDetailsRepository repositoryDetailsRepository;

    // szczegóły prosto z GitHuba - błędy obsługuje GithubErrorDecoder
    public GithubRepositoryDto getRepository(String owner, String repositoryName) {
        return githubClient.getRepository(owner, repositoryName);
    }

    public RepositoryDetails saveRepository(String owner, String repositoryName) {
        validateNotSaved(toFullName(owner, repositoryName));
        GithubRepositoryDto githubRepository = githubClient.getRepository(owner, repositoryName);
        return repositoryDetailsRepository.save(RepositoryDetails.create(githubRepository));
    }

    // szczegóły tylko z lokalnej bazy, bez wołania GitHuba
    @Transactional(readOnly = true)
    public RepositoryDetails getLocalRepository(String owner, String repositoryName) {
        return findLocalRepositoryOrThrow(owner, repositoryName);
    }

    public RepositoryDetails updateRepository(String owner, String repositoryName) {
        RepositoryDetails repositoryDetails = findLocalRepositoryOrThrow(owner, repositoryName);
        GithubRepositoryDto githubRepository = githubClient.getRepository(owner, repositoryName);
        repositoryDetails.update(githubRepository);
        return repositoryDetailsRepository.save(repositoryDetails);
    }

    @Transactional
    public void deleteRepository(String owner, String repositoryName) {
        repositoryDetailsRepository.delete(findLocalRepositoryOrThrow(owner, repositoryName));
    }

    // sprawdzamy w bazie przed wołaniem GitHuba - oszczędzamy limit zapytań
    private void validateNotSaved(String fullName) {
        if (repositoryDetailsRepository.existsByFullNameIgnoreCase(fullName)) {
            throw new RepositoryAlreadySavedException(fullName);
        }
    }

    private RepositoryDetails findLocalRepositoryOrThrow(String owner, String repositoryName) {
        String fullName = toFullName(owner, repositoryName);
        return repositoryDetailsRepository.findByFullNameIgnoreCase(fullName)
                .orElseThrow(() -> new LocalRepositoryNotFoundException(fullName));
    }

    private String toFullName(String owner, String repositoryName) {
        return owner + "/" + repositoryName;
    }
}