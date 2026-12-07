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
@RequestMapping("/repositories")
@RequiredArgsConstructor
public class RepositoryController {

    private final RepositoryService repositoryService;
    private final RepositoryMapper repositoryMapper;

    // GET /repositories/octocat/Hello-World
    @GetMapping("/{owner}/{repository-name}")
    public RepositoryDetailsDto getRepository(@PathVariable("owner") String owner,
                                              @PathVariable("repository-name") String repositoryName) {
        return repositoryMapper.toDto(repositoryService.getRepository(owner, repositoryName));
    }
}