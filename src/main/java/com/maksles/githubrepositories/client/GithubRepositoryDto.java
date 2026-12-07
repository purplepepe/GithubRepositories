package com.maksles.githubrepositories.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

// odpowiedź z API GitHuba - nazwy pól w JSON są w snake_case
public record GithubRepositoryDto(
        @JsonProperty("full_name") String fullName,
        String description,
        @JsonProperty("clone_url") String cloneUrl,
        @JsonProperty("stargazers_count") int stargazersCount,
        @JsonProperty("created_at") Instant createdAt
) {
}