package com.maksles.githubrepositories.exception;

import com.maksles.githubrepositories.dto.ErrorDto;
import feign.FeignException;
import feign.RetryableException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// zamienia wyjątki z GithubErrorDecoder na odpowiedzi HTTP dla klienta
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RepositoryNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDto handleNotFound(RepositoryNotFoundException exception) {
        return new ErrorDto(exception.getMessage());
    }

    @ExceptionHandler(GithubRateLimitException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorDto handleRateLimit(GithubRateLimitException exception) {
        return new ErrorDto(exception.getMessage());
    }

    // GitHub nie odpowiedział mimo ponowień (timeout albo 502/503/504)
    @ExceptionHandler(RetryableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorDto handleUnavailable(RetryableException exception) {
        return new ErrorDto("GitHub is unavailable, try again later");
    }

    // inny nieoczekiwany błąd z GitHuba
    @ExceptionHandler(FeignException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorDto handleGithubError(FeignException exception) {
        return new ErrorDto("Unexpected error from GitHub API");
    }
}