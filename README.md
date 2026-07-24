# Page Pulse

Page Pulse is a production-ready backend application built with **Java 17** and **Spring Boot 3.3.x**. It allows users to audit public URLs and returns useful website information, such as the status code, response time, page size, title, and more.

## Project Overview

Built for the **Digital Heroes Training Task**, Page Pulse follows clean architecture, solid design principles, and enterprise best practices.

### Key Features
- **URL Auditing**: Fetch metadata like status code, headers, title (via JSoup), page size, and response time.
- **Robust Validation**: Rejects localhost, private IPs, and malformed URLs.
- **Rate Limiting**: Protects endpoints using Bucket4j (100 requests / minute per IP).
- **Concurrency Control**: Semaphores limit concurrent outbound requests to max 20.
- **Caching**: Caffeine cache for audited results (default 5 min TTL).
- **Comprehensive Logging**: Uses SLF4J + MDC for UUID-based request tracing.
- **Modern UI**: A responsive, single-page UI with dark/light mode included.
- **Swagger / OpenAPI**: Complete API documentation out-of-the box.

## Architecture

The application adheres to clean architecture with the following packages:
- `config`: Spring Beans, Cache, OpenAPI, Interceptors.
- `controller`: REST endpoints containing no business logic.
- `service`: Core business logic, HTTP client interactions, and JSoup parsing.
- `dto`: Request and response objects.
- `exception`: Global `@ControllerAdvice` exception handling.
- `middleware`: Rate limiting interceptor.
- `logging`: MDC filter for request ID tracing.
- `validator`: Custom annotations for strict URL validation.

## Installation

### Prerequisites
- Java 17
- Maven 3.8+

### Running Locally

1. Clone the repository
2. Navigate to the project root: `cd page-pulse`
3. Build the project:
   ```bash
   mvn clean install
   ```
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```
   
The application will start on `http://localhost:8080`.

## Configuration

You can configure the application via environment variables or in `application.yml`:

| Environment Variable | Description | Default |
|----------------------|-------------|---------|
| `PORT` | Server Port | `8080` |
| `CACHE_TTL` | Cache duration in seconds | `300` |
| `RATE_LIMIT` | Requests per minute per IP | `100` |
| `REQUEST_TIMEOUT` | Outbound request timeout in ms | `5000` |

## API Documentation

Swagger UI is available at:
[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### Sample Request

`POST /api/v1/audit`
```json
{
   "url": "https://openai.com"
}
```

### Sample Response

```json
{
   "success": true,
   "requestId": "a1b2c3d4-e5f6-7890-1234-567890abcdef",
   "timestamp": "2023-10-25T10:00:00.000Z",
   "data": {
      "url": "https://openai.com",
      "statusCode": 200,
      "responseTime": 243,
      "title": "OpenAI",
      "contentType": "text/html; charset=utf-8",
      "pageSize": "15.4 KB",
      "https": true,
      "headers": {
         "server": "cloudflare"
      },
      "cached": false
   }
}
```

### Error Codes

The application provides structured error responses:
- `INVALID_URL` (400 Bad Request): Provided URL is invalid, private, or malformed.
- `REQUEST_TIMEOUT` (504 Gateway Timeout): Target website took > 5 seconds to respond.
- `RATE_LIMIT_EXCEEDED` (429 Too Many Requests): Exceeded 100 requests per minute or 20 concurrent audits.
- `IO_ERROR` (502 Bad Gateway): General IO issues connecting to target.
- `INTERNAL_SERVER_ERROR` (500): Unknown error.

## Testing & CI

Unit tests are written using **JUnit 5** and **Mockito**, covering all major layers (Controllers, Services, Validators).

Run tests with:
```bash
mvn test
```

GitHub Actions (`.github/workflows/ci.yml`) is set up to automatically build and run tests on every push and pull request.

## Deployment

This application is ready to be deployed to platforms like **Render**. You can deploy it using the standard Java Maven Build environment, configuring the start command as:
```bash
java -jar target/page-pulse-0.0.1-SNAPSHOT.jar
```
Remember to supply the necessary Environment Variables inside the Render dashboard.

## Future Improvements
- Implement Redis cache for distributed setups.
- Extract metrics for Prometheus/Grafana.
- Add advanced HTML content safety checks.
