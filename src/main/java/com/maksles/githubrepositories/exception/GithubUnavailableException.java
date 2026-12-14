package com.maksles.githubrepositories.exception;

public class GithubUnavailableException extends RuntimeException {

    public GithubUnavailableException(String repository, Throwable cause) {
        super("Github is unavailable and repository is not saved locally: " + repository, cause);
    }
}
