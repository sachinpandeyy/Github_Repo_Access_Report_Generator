# GitHub Access Report Service

## Overview
This is a Spring Boot application built with Spring WebFlux that generates an access report for GitHub organizations or individual users. The service connects to the GitHub API, retrieves all repositories belonging to a specified organization (or user), and concurrently fetches the collaborators for each repository. It then aggregates this data into a structured JSON report mapping each user to the repositories they have access to.

## Features
- **Reactive & Non-Blocking:** Built with Spring WebFlux (`WebClient`) to perform highly concurrent API calls, avoiding sequential blocking and improving performance at scale.
- **Pagination Support:** Automatically handles GitHub's pagination for both repositories and collaborators, scaling to support 100+ repositories and 1000+ users.
- **Dual Support:** Can generate reports for both GitHub Organizations and Personal User Accounts.
- **Graceful Error Handling:** Catches and logs HTTP 403/404 errors (e.g., when the token lacks permission to view collaborators for a specific repository) without failing the entire aggregation process.

## Prerequisites
- Java 17 or higher
- Maven 3.8+
- A GitHub Personal Access Token (PAT) with `read:org` and `repo` scopes.

## How Authentication is Configured
Authentication is handled via a GitHub Personal Access Token (PAT) passed as an environment variable or application property. 

The `WebClientConfig` injects this token into the `Authorization` header (`Bearer <token>`) for every outgoing request to the GitHub API.

**To configure your token:**
We recommend setting the token as an environment variable before running the application:

**Linux/macOS:**
```bash
export GITHUB_TOKEN="your_github_personal_access_token"
```

**Windows (Command Prompt):**
```cmd
set GITHUB_TOKEN=your_github_personal_access_token
```

**Windows (PowerShell):**
```powershell
$env:GITHUB_TOKEN="your_github_personal_access_token"
```

*(Alternatively, you can place it directly in `src/main/resources/application.properties` as `github.token=your_token` for local testing, but do not commit your token to version control).*

## How to Run the Project
1. Clone the repository to your local machine.
2. Navigate to the project root directory.
3. Ensure your `GITHUB_TOKEN` environment variable is set.
4. Run the application using the Maven wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(On Windows, use `mvnw spring-boot:run`)*

The application will start on `http://localhost:8080`.

## How to Call the API Endpoint
The service exposes a single REST API endpoint at `/api/v1/access-report`.

**For an Organization:**
```bash
curl "http://localhost:8080/api/v1/access-report?org=your-organization-name"
```

**For a Personal User Account:**
```bash
curl "http://localhost:8080/api/v1/access-report?user=your-username"
```

**Sample JSON Output:**
```json
{
  "sachinpandeyy": [
    "Ecommerce",
    "News-Blog-Posting-Site"
  ],
  "shiva5552": [
    "News-Blog-Posting-Site"
  ]
}
```

## Design Decisions & Assumptions
1. **Concurrency and Scale:** Since organizations can have 100+ repositories, making sequential API calls to fetch collaborators for each repository would be extremely slow. We chose **Spring WebFlux** (Project Reactor) to map the initial `Flux<RepositoryDto>` directly into parallel network calls to fetch collaborators. A thread-safe `ConcurrentHashMap` is used to safely aggregate the results from multiple reactive threads.
2. **Pagination Strategy:** GitHub's API paginates results (default 30, max 100 per page). We implemented recursive pagination logic in `GitHubClient.java` that dynamically requests `page+1` until a page returns less than 100 results. This guarantees we fetch all records without hardcoding page limits.
3. **Error Resilience:** If a token lacks admin rights to a specific repository, GitHub throws a `403 Forbidden` on the collaborators endpoint. Instead of letting this crash the entire stream, we use `.onErrorResume()` to catch the error, log it, and return an empty stream for that specific repository, allowing the rest of the report to generate successfully.
4. **Endpoint Affiliation:** For personal users (`?user=`), we explicitly use the `/user/repos` endpoint with `affiliation=owner` to ensure we retrieve both public and private repositories owned by the user, rather than repositories where they are merely a collaborator.