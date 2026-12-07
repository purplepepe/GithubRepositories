package com.maksles.githubrepositories.controller;

import com.maksles.githubrepositories.dto.RepositoryDetailsDto;
import com.maksles.githubrepositories.mapper.RepositoryMapper;
import com.maksles.githubrepositories.service.RepositoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/repositories")
@RequiredArgsConstructor
public class RepositoryController {

    private final RepositoryService repositoryService;
    private final RepositoryMapper repositoryMapper;

    @GetMapping("/{owner}/{repository-name}")
    public RepositoryDetailsDto getRepository(@PathVariable("owner") String owner,
                                              @PathVariable("repository-name") String repositoryName) {
        return repositoryMapper.toDto(repositoryService.getRepository(owner, repositoryName));
    }

    @PostMapping("/{owner}/{repository-name}")
    @ResponseStatus(HttpStatus.CREATED)
    public RepositoryDetailsDto saveRepository(@PathVariable("owner") String owner,
                                               @PathVariable("repository-name") String repositoryName) {
        return repositoryMapper.toDto(repositoryService.saveRepository(owner, repositoryName));
    }
}