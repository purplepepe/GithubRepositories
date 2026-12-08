package com.maksles.githubrepositories.exception;

// repozytorium jest już zapisane w lokalnej bazie
public class RepositoryAlreadySavedException extends RuntimeException {

    public RepositoryAlreadySavedException(String repository) {
        super("Repository already saved: " + repository);
    }
}