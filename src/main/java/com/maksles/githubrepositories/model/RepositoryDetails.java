package com.maksles.githubrepositories.model;

import com.maksles.githubrepositories.client.GithubRepositoryDto;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "repository_details")
@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RepositoryDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String fullName;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String cloneUrl;

    @Column(nullable = false)
    private int stars;

    @Column(nullable = false)
    private Instant createdAt;

    public static RepositoryDetails create(GithubRepositoryDto githubRepository) {
        return new RepositoryDetails(null, githubRepository.fullName(), githubRepository.description(),
                githubRepository.cloneUrl(), githubRepository.stargazersCount(), githubRepository.createdAt());
    }

    public void update(GithubRepositoryDto githubRepository){
        this.description = githubRepository.description();
        this.cloneUrl = githubRepository.cloneUrl();
        this.stars = githubRepository.stargazersCount();
    }
}
