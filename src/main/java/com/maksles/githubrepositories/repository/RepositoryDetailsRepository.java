package com.maksles.githubrepositories.repository;

import com.maksles.githubrepositories.model.RepositoryDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepositoryDetailsRepository extends JpaRepository<RepositoryDetails, Long> {

    boolean existsByFullNameIgnoreCase(String fullName);

    Optional<RepositoryDetails> findByFullNameIgnoreCase(String fullName);
}
