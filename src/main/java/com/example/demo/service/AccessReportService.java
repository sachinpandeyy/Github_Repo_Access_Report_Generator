package com.example.demo.service;

import com.example.demo.client.GitHubClient;
import com.example.demo.model.RepositoryDto;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.ArrayList;

@Service
public class AccessReportService {

    private final GitHubClient gitHubClient;

    public AccessReportService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    /**
     * Aggregates the mapping of Users -> List of Repositories they have access to.
     * WebFlux handles processing these nested network calls highly concurrently.
     */
    public Mono<Map<String, List<String>>> generateAccessReport(String targetName, boolean isOrg) {
        Map<String, List<String>> userToReposMap = new ConcurrentHashMap<>();

        return gitHubClient.getRepositories(targetName, isOrg)
                .flatMap(repo -> gitHubClient.getCollaborators(repo.getOwner().getLogin(), repo.getName())
                        .doOnNext(user -> {
                            userToReposMap.computeIfAbsent(user.getLogin(), k -> new ArrayList<>())
                                    .add(repo.getName());
                        })
                )
                .then(Mono.just(userToReposMap));
    }
}
