package com.reliaquest.api.connector;

import com.reliaquest.api.connector.dto.*;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmployeeApiConnector {

    private final WebClient webClient;

    public List<ExternalEmployee> getAllEmployees() {
        log.info("Fetching all employees");
        return Objects.requireNonNull(webClient
                        .get()
                        .uri("")
                        .retrieve()
                        .onStatus(HttpStatusCode::isError, response -> {
                            log.error("Failed to fetch employees. Status: {}", response.statusCode());
                            return Mono.error(
                                    new RuntimeException("Failed to fetch employees: " + response.statusCode()));
                        })
                        .bodyToMono(ExternalEmployeeListResponse.class)
                        .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                                .filter(throwable -> throwable instanceof WebClientResponseException.TooManyRequests))
                        .doOnSuccess(resp ->
                                log.debug("Fetched {} employees", resp.getData().size()))
                        .block())
                .getData();
    }

    public ExternalEmployee getEmployeeById(String id) {
        log.info("Fetching employee by id: {}", id);
        return Objects.requireNonNull(webClient
                        .get()
                        .uri( "/{id}", id)
                        .retrieve()
                        .onStatus(HttpStatusCode::isError, response -> {
                            log.error("Failed to fetch employee [{}]. Status: {}", id, response.statusCode());
                            return Mono.error(
                                    new RuntimeException("Failed to fetch employee: " + response.statusCode()));
                        })
                        .bodyToMono(ExternalEmployeeResponse.class)
                        .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .filter(throwable -> throwable instanceof WebClientResponseException.TooManyRequests))

                .doOnSuccess(resp -> log.debug("Fetched employee: {}", resp.getData()))
                        .block())
                .getData();
    }

    public ExternalEmployee createEmployee(ExternalCreateEmployeeRequest request) {
        log.info("Creating employee with name: {}", request.getName());
        return Objects.requireNonNull(webClient
                        .post()
                        .uri("")
                        .bodyValue(request)
                        .retrieve()
                        .onStatus(HttpStatusCode::isError, response -> {
                            log.error(
                                    "Failed to create employee [{}]. Status: {}",
                                    request.getName(),
                                    response.statusCode());
                            return Mono.error(
                                    new RuntimeException("Failed to create employee: " + response.statusCode()));
                        })
                        .bodyToMono(ExternalEmployeeResponse.class)
                        .doOnSuccess(resp -> log.debug("Created employee: {}", resp.getData()))
                        .block())
                .getData();
    }

    public Boolean deleteEmployee(ExternalDeleteEmployeeRequest externalDeleteEmployeeRequest) {
        log.info("Deleting employee with name: {}", externalDeleteEmployeeRequest.getName());
        return Objects.requireNonNull(webClient
                        .method(HttpMethod.DELETE)
                        .uri("")
                        .bodyValue(externalDeleteEmployeeRequest)
                        .retrieve()
                        .onStatus(HttpStatusCode::isError, response -> {
                            log.error("Failed to delete employee [{}]. Status: {}", externalDeleteEmployeeRequest.getName(), response.statusCode());
                            return Mono.error(
                                    new RuntimeException("Failed to delete employee: " + response.statusCode()));
                        })
                        .bodyToMono(ExternalDeleteEmployeeResponse.class)
                        .doOnSuccess(resp -> log.debug("Deleted employee [{}]: {}", externalDeleteEmployeeRequest.getName(), resp.getData()))
                        .block())
                .getData();
    }
}
