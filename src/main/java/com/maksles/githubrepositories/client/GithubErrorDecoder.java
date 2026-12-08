package com.maksles.githubrepositories.client;

import com.maksles.githubrepositories.exception.GithubRateLimitException;
import com.maksles.githubrepositories.exception.RepositoryNotFoundException;
import feign.FeignException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;

// zamienia odpowiedź HTTP z kodem błędu na odpowiedni wyjątek
// retry wykona się tylko wtedy, gdy zwrócimy RetryableException
public class GithubErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        if (status == 404) {
            return new RepositoryNotFoundException(extractRepository(response));
        }
        if (status == 403 || status == 429) {
            return new GithubRateLimitException();
        }
        FeignException exception = FeignException.errorStatus(methodKey, response);
        if (status == 503) {
            // błąd chwilowy: RetryableException pozwala Retryerowi ponowić zapytanie
            return new RetryableException(status, "GitHub is temporarily unavailable",
                    response.request().httpMethod(), exception, (Long) null, response.request());
        }
        return exception;   // pozostałe błędy bez ponawiania
    }

    // z adresu .../repos/owner/repo wyciągamy "owner/repo" do komunikatu
    private String extractRepository(Response response) {
        String url = response.request().url();
        return url.substring(url.indexOf("/repos/") + "/repos/".length());
    }
}