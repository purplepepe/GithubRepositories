package com.maksles.githubrepositories.dto;

import java.time.Instant;

// odpowiedź naszego API
public record RepositoryDetailsDto(
        String fullName,
        String description,
        String cloneUrl,
        int stars,
        Instant createdAt
) {
}