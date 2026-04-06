package com.example.demo.client;

import com.example.demo.model.RepositoryDto;
import com.example.demo.model.UserDto;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class GitHubClient {

    private final WebClient webClient;

    public GitHubClient(WebClient gitHubWebClient) {
        this.webClient = gitHubWebClient;
    }

    /**
     * Recursively fetches all repositories for a user or an organization.
     */
    public Flux<RepositoryDto> getRepositories(String targetName, boolean isOrg) {
        return fetchRepositoriesPage(targetName, isOrg, 1);
    }

    private Flux<RepositoryDto> fetchRepositoriesPage(String targetName, boolean isOrg, int page) {
        return webClient.get()
                .uri(uriBuilder -> {
                    if (isOrg) {
                        return uriBuilder
                                .path("/orgs/{org}/repos")
                                .queryParam("per_page", 100)
                                .queryParam("page", page)
                                .build(targetName);
                    } else {
                        return uriBuilder
                                .path("/user/repos")
                                .queryParam("affiliation", "owner")
                                .queryParam("per_page", 100)
                                .queryParam("page", page)
                                .build();
                    }
                })
                .retrieve()
                .bodyToFlux(RepositoryDto.class)
                .collectList()
                .flatMapMany(repos -> {
                    if (repos.isEmpty()) return Flux.empty();
                    if (repos.size() == 100) {
                        return Flux.fromIterable(repos).concatWith(fetchRepositoriesPage(targetName, isOrg, page + 1));
                    }
                    return Flux.fromIterable(repos);
                });
    }

    /**
     * Recursively fetches all users/collaborators for a specific repository.
     */
    public Flux<UserDto> getCollaborators(String owner, String repoName) {
        return fetchCollaboratorsPage(owner, repoName, 1)
                // Fallback gracefully since some repos might be restricted or throw 403s
                .onErrorResume(e -> {
                    System.err.println("Failed to fetch collaborators for " + owner + "/" + repoName + ": " + e.getMessage());
                    return Flux.empty();
                });
    }

    private Flux<UserDto> fetchCollaboratorsPage(String owner, String repoName, int page) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/repos/{owner}/{repo}/collaborators")
                        .queryParam("per_page", 100)
                        .queryParam("page", page)
                        .build(owner, repoName))
                .retrieve()
                .bodyToFlux(UserDto.class)
                .collectList()
                .flatMapMany(users -> {
                    if (users.isEmpty()) return Flux.empty();
                    if (users.size() == 100) {
                        return Flux.fromIterable(users).concatWith(fetchCollaboratorsPage(owner, repoName, page + 1));
                    }
                    return Flux.fromIterable(users);
                });
    }
}
