package com.example.github.controller;

import com.example.github.service.AccessReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AccessReportController {

    private final AccessReportService accessReportService;

    public AccessReportController(AccessReportService accessReportService) {
        this.accessReportService = accessReportService;
    }

    @GetMapping("/access-report")
    public Mono<ResponseEntity<Map<String, List<String>>>> getAccessReport(
            @RequestParam(required = false) String org,
            @RequestParam(required = false) String user) {
        
        if ((org == null || org.isBlank()) && (user == null || user.isBlank())) {
            return Mono.just(ResponseEntity.badRequest().build());
        }

        boolean isOrg = org != null && !org.isBlank();
        String targetName = isOrg ? org : user;

        return accessReportService.generateAccessReport(targetName, isOrg)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
