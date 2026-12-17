package com.maksles.githubrepositories.exception;

import com.maksles.githubrepositories.dto.ErrorDto;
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

    // Github nie odpowiada, a fallback nie znalazł repozytorium w lokalnej bazie
    @ExceptionHandler(GithubUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorDto handleGithubUnavailable(GithubUnavailableException exception) {
        return new ErrorDto(exception.getMessage());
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

    // dwa równoczesne zapisy tego samego repo - zatrzymał je UNIQUE w bazie
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorDto handleDataIntegrity(DataIntegrityViolationException exception) {
        return new ErrorDto("Repository already saved");
    }
}