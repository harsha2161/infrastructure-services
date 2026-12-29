# Infrastructure Services

This repository contains the shared infrastructure components for a Spring-based microservices system: an API gateway, a Eureka service registry, and a common event DTO module.

## Architecture

```mermaid
flowchart LR
    Client[HTTP client] -->|/api/v1/auth/** and /api/v1/users/**| Gateway[API Gateway :8082]
    Gateway <-->|registers and fetches service registry| Eureka[Discovery Service / Eureka :8761]
    Gateway -->|lb://AUTH-SERVICE| Auth[Auth Service<br/>external to this repository]
    Gateway -->|lb://USER-SERVICE| User[User Service<br/>external to this repository]
    Common[Common Event :8080 by default] -->|Eureka client| Eureka
```

The gateway uses Spring Cloud Gateway's reactive WebFlux server and Eureka-backed load balancing. It forwards `/api/v1/auth/**` to registered instances of `AUTH-SERVICE` and `/api/v1/users/**` to `USER-SERVICE`. The auth and user service implementations are not included in this repository; they must be running and registered with Eureka for these routes to resolve.

`discovery-service` is the Eureka server. It runs on port `8761` and is configured not to register itself as a client.

`common-event` currently contains `AuthEventDTO` and is packaged as a runnable Spring Boot application with the Eureka client dependency. It uses the default HTTP port `8080` and, with its current defaults, registers with Eureka under `common-event`. No message broker, event publisher, or event consumer is configured in this repository.

## Modules

| Module | Role | Main class | Default port |
| --- | --- | --- | ---: |
| `api-gateway` | Reactive HTTP gateway and Eureka client | `ApiGatewayApplication` | `8082` |
| `discovery-service` | Eureka service registry | `DiscoveryServiceApplication` | `8761` |
| `common-event` | Shared auth event DTO and runnable Eureka client | `CommonEventApplication` | `8080` (Spring Boot default) |

Each directory is an independent Maven project. There is no root Maven aggregator project.

## Versions

Versions below are declared in each module's `pom.xml`.

| Module | Artifact version | Spring Boot | Spring Cloud | Java |
| --- | --- | --- | --- | --- |
| `api-gateway` | `0.0.1-SNAPSHOT` | `4.2.1` | `2026.0.1` | `25` |
| `discovery-service` | `0.0.1-SNAPSHOT` | `4.2.1` | `2026.0.1` | `25` |
| `common-event` | `0.0.1-SNAPSHOT` | `4.2.1` | `2026.0.1` | `25` |

All modules include the Maven Wrapper configured for Apache Maven `3.10.2`.

## Run locally

Use Java 25. Start each application in a separate terminal, from its module directory. On Windows:

```powershell
cd discovery-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd api-gateway
.\mvnw.cmd spring-boot:run
```

To run the common-event application as well:

```powershell
cd common-event
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `./mvnw spring-boot:run` in place of `.\mvnw.cmd spring-boot:run`. Start the discovery service before the gateway and any Eureka clients. The gateway points to `http://localhost:8761/eureka/` by default. Auth and user services need to be available separately and register with service IDs matching `AUTH-SERVICE` and `USER-SERVICE`.

## Gateway routes and configuration

| Route ID | Path predicate | Discovery target |
| --- | --- | --- |
| `auth-service` | `/api/v1/auth/**` | `lb://AUTH-SERVICE` |
| `user-service` | `/api/v1/users/**` | `lb://USER-SERVICE` |

The gateway settings are in [`api-gateway/src/main/resources/application.properties`](api-gateway/src/main/resources/application.properties). The registry listens on port `8761`; its settings are in [`discovery-service/src/main/resources/application.properties`](discovery-service/src/main/resources/application.properties). `common-event` currently only sets its application name in its [application properties](common-event/src/main/resources/application.properties).

## Repository layout

```text
.
|-- api-gateway/
|   |-- pom.xml
|   `-- src/main/
|-- common-event/
|   |-- pom.xml
|   `-- src/main/java/com/example/common_event/dto/AuthEventDTO.java
`-- discovery-service/
    |-- pom.xml
    `-- src/main/
```
