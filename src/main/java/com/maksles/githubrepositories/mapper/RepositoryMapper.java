package com.maksles.githubrepositories.mapper;

import com.maksles.githubrepositories.client.GithubRepositoryDto;
import com.maksles.githubrepositories.dto.RepositoryDetailsDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

// MapStruct sam wygeneruje implementację przy kompilacji
@Mapper(componentModel = "spring")
public interface RepositoryMapper {

    // stargazersCount z GitHuba -> stars w naszej odpowiedzi, reszta pól ma te same nazwy
    @Mapping(source = "stargazersCount", target = "stars")
    RepositoryDetailsDto toDto(GithubRepositoryDto repository);
}