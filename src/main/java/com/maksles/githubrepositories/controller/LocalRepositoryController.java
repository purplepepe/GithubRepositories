package com.maksles.githubrepositories.controller;

import com.maksles.githubrepositories.dto.RepositoryDetailsDto;
import com.maksles.githubrepositories.mapper.RepositoryMapper;
import com.maksles.githubrepositories.service.RepositoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/local/repositories")
@RequiredArgsConstructor
public class LocalRepositoryController {

    private final RepositoryService repositoryService;
    private final RepositoryMapper repositoryMapper;

    @GetMapping("/{owner}/{repository-name}")
    public RepositoryDetailsDto getLocalRepository(@PathVariable("owner") String owner,
                                                   @PathVariable("repository-name") String repositoryName) {
        return repositoryMapper.toDto(repositoryService.getLocalRepository(owner, repositoryName));
    }
}
