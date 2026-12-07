package com.maksles.githubrepositories.exception;

import com.maksles.githubrepositories.dto.ErrorDto;
import feign.FeignException;
import feign.RetryableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// zamienia wyjątki aplikacji na odpowiedzi HTTP dla klienta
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

    // repozytorium nie zostało jeszcze zapisane w lokalnej bazie
    @ExceptionHandler(LocalRepositoryNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDto handleLocalNotFound(LocalRepositoryNotFoundException exception) {
        return new ErrorDto(exception.getMessage());
    }

    // repozytorium jest już zapisane w lokalnej bazie
    @ExceptionHandler(RepositoryAlreadySavedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorDto handleAlreadySaved(RepositoryAlreadySavedException exception) {
        return new ErrorDto(exception.getMessage());
    }

    // dwa równoczesne zapisy tego samego repozytorium - zatrzymał je UNIQUE w bazie
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorDto handleDataIntegrity(DataIntegrityViolationException exception) {
        return new ErrorDto("Repository already saved");
    }
}