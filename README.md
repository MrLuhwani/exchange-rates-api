# exchangerate-api

A small Spring Boot service that exposes exchange rate data via a simple REST API.

## Features
- Provides exchange rates for a requested currency code (default: NGN).
- Simple, opinionated JSON response wrapper `ApiResponse` for uniform responses.

## Quick start

Prerequisites:
- Java 21
- Maven (or use the included wrapper)

Build and run (Linux/macOS):

```bash
mvn clean package
mvn spring-boot:run
```

Windows (using wrapper):

```powershell
mvnw.cmd clean package
mvnw.cmd spring-boot:run
```

Run tests:

```bash
mvn test
```

No tests have been added in the current implementation

## Configuration
- Base API path is configured in [src/main/resources/application.properties](src/main/resources/application.properties) via `app.api.base-url` (default: `/api/v1/rates`).

Other application properties can be set in the same file or via environment variables.

## API

Base URL: configured by `app.api.base-url` (default `/api/v1/rates`).

- **GET /** — API index that returns available links and the configured `app.api.base-url` (see [src/main/java/dev/luhwani/exchangerateapi/controller/HomeController.java](src/main/java/dev/luhwani/exchangerateapi/controller/HomeController.java)).

- **GET /api/v1/rates?currency={CODE}** — Returns a list of exchange rate responses. Default query value is `NGN`. The controller enforces that `currency` must be a 3-character code (see [src/main/java/dev/luhwani/exchangerateapi/controller/ExchangeRateController.java](src/main/java/dev/luhwani/exchangerateapi/controller/ExchangeRateController.java)).

Example request (default currency NGN):

```bash
curl -s "http://localhost:8080/api/v1/rates"
```

Example request (USD):

```bash
curl -s "http://localhost:8080/api/v1/rates?currency=USD"
```

Responses are wrapped in the project's `ApiResponse` DTO.

## Project layout
- Main source: [src/main/java](src/main/java)
- Properties: [src/main/resources/application.properties](src/main/resources/application.properties)
- Controllers: [src/main/java/dev/luhwani/exchangerateapi/controller](src/main/java/dev/luhwani/exchangerateapi/controller)

## Development notes
- Exchange rate providers live under `client.impl` (for example `FrankFurtherExchangeRateProvider`).
- Service logic is in `ExchangeRateService`.

## Planned Features
- Rate limiting
- cache to store rates
- rates between two specific currency pairs
- direct conversion from one currency to another