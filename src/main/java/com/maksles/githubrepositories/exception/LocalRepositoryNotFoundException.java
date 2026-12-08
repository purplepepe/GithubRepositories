package com.maksles.githubrepositories.exception;

// repozytorium nie zostało jeszcze zapisane w lokalnej bazie
public class LocalRepositoryNotFoundException extends RuntimeException {

    public LocalRepositoryNotFoundException(String repository) {
        super("Repository not found in local database: " + repository);
    }
}