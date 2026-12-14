package com.maksles.githubrepositories.mapper;

import com.maksles.githubrepositories.client.GithubRepositoryDto;
import com.maksles.githubrepositories.dto.RepositoryDetailsDto;
import com.maksles.githubrepositories.model.RepositoryDetails;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

// MapStruct sam wygeneruje implementację przy kompilacji
@Mapper(componentModel = "spring")
public interface RepositoryMapper {

    // stargazersCount z GitHuba -> stars w naszej odpowiedzi, reszta pól ma te same nazwy
    @Mapping(source = "stargazersCount", target = "stars")
    RepositoryDetailsDto toDto(GithubRepositoryDto repository);

    // encja z bazy -> nasze DTO, wszystkie pola mają te same nazwy
    RepositoryDetailsDto toDto(RepositoryDetails repositoryDetails);

    // encja z bazy -> format GitHuba, używane przez fallback klienta
    @Mapping(source = "stars", target = "stargazersCount")
    GithubRepositoryDto toGithubDto(RepositoryDetails repositoryDetails);
}