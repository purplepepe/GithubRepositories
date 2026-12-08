package com.maksles.githubrepositories.exception;

// GitHub zwrócił 403/429 - przekroczony limit zapytań do API
public class GithubRateLimitException extends RuntimeException {

    public GithubRateLimitException() {
        super("GitHub API rate limit exceeded, try again later");
    }
}