package com.maksles.githubrepositories.exception;

// GitHub zwrócił 404 - takie repozytorium nie istnieje
public class RepositoryNotFoundException extends RuntimeException {

    public RepositoryNotFoundException(String repository) {
        super("Repository not found: " + repository);
    }
}