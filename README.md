# Testing Config Server Workspace

This repository contains two Spring applications that demonstrate centralized configuration with **Spring Cloud Config**:

- `config-server/` → a Config Server that serves properties from local files.
- `demo/` → a client service that reads config from the Config Server and exposes it via an endpoint.

## 1) Functional Overview

### `config-server` module
- Runs on port **8888**.
- Uses the **native** backend (`spring.profiles.active=native`) and reads configuration from:
  - `file:./config`
  - `classpath:/config`
- Exposes standard Spring Cloud Config endpoints, such as:
  - `GET /demo/default` to fetch properties for app name `demo` and profile `default`.

Key files:
- `config-server/src/main/java/com/example/config_server/ConfigServerApplication.java`
- `config-server/src/main/resources/application.properties`
- `config-server/config/demo.properties`

### `demo` module
- A Spring Boot app that imports remote config from `http://localhost:8888` using:
  - `spring.config.import=optional:configserver:http://localhost:8888`
- Exposes:
  - `GET /message` → returns `demo.message`.
- Fallback behavior:
  - If remote config is unavailable, the app still starts (because `optional:` is used) and falls back to local/default values.

Key files:
- `demo/src/main/java/com/example/demo/MessageController.java`
- `demo/src/main/resources/application.properties`

## 2) Main Issue Found (and Fix)

### Issue
The config server property file used a mismatched key (`config.demo.message`) while the demo service expects `demo.message` in `MessageController`.

Result: remote value may not override as intended and behavior appears inconsistent.

### Fix Applied
Updated `config-server/config/demo.properties` to publish:
- `demo.message=...`
- `app.feature.enabled=true`

This aligns server-published keys with client-consumed keys and makes `/message` deterministic when Config Server is reachable.

## 3) Other Practical Improvements

### Maven wrapper execution permissions
If `./mvnw` returns `Permission denied`, set execute permission:

```bash
chmod +x config-server/mvnw demo/mvnw
```

This is now already set in this repo.

## 4) How to Run

## Prerequisites
- Java 17+
- Network access for Maven dependencies (first run)

### Start Config Server
```bash
cd config-server
./mvnw spring-boot:run
```

Verify config endpoint:
```bash
curl http://localhost:8888/demo/default
```

### Start Demo Service
In a second terminal:
```bash
cd demo
./mvnw spring-boot:run
```

Verify message endpoint:
```bash
curl http://localhost:8080/message
```

## 5) Use Cases

- **Centralized config management** across services.
- **Environment/profile-based config** (e.g., `demo-dev.properties`, `demo-prod.properties`).
- **Operational toggles** (`app.feature.enabled`) without repackaging apps.
- **Local development parity** with production-style config architecture.

## 6) Troubleshooting

### `/message` returns fallback/default
- Ensure Config Server is up first.
- Check `http://localhost:8888/demo/default` contains `demo.message`.
- Ensure `spring.config.import` points to the right URL.

### Demo starts even when Config Server is down
- Expected due to `optional:configserver:`.
- If you want strict startup dependency, remove `optional:`.

### Maven wrapper fails to run
- Run `chmod +x mvnw` in each module.

### Maven dependency download fails
- Check internet/proxy/firewall settings.

## 7) Recommended Next Enhancements

- Add profile-specific files (`demo-dev.properties`, `demo-prod.properties`) in `config-server/config/`.
- Add Spring Boot Actuator health/readiness checks to both services.
- Add integration tests that assert `/message` behavior with and without Config Server.


## 8) Code-Level Documentation Added

To make maintenance easier, inline JavaDoc comments are now included in:
- `config-server/src/main/java/com/example/config_server/ConfigServerApplication.java`
- `demo/src/main/java/com/example/demo/MessageController.java`
- `demo/src/test/java/com/example/demo/MessageControllerWebTest.java`

These comments explain what each class does, where configuration values come from, and what the test is validating.

## 9) Test Cases Covered

### Existing
- `ConfigServerApplicationTests#contextLoads` checks Config Server context startup.
- `DemoApplicationTests#contextLoads` checks Demo application context startup.

### Added
- `MessageControllerWebTest#messageEndpointReturnsConfiguredProperty`
  - Starts Spring test context with `demo.message=Hello from test case`.
  - Calls `GET /message` through `MockMvc`.
  - Verifies HTTP `200 OK` and exact response body.

### Run tests
```bash
cd config-server && ./mvnw test
cd ../demo && ./mvnw test
```
