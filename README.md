### Ticketing API

- Endpoint: POST /api/draft-price
- Content-Type: application/json
- Request body example:

{
  "route": "Vilnius, Lithuania",
  "passengers": [
    { "type": "ADULT", "luggage": ["bag-1", "bag-2"] },
    { "type": "CHILD", "luggage": ["bag-1"] }
  ]
}

- Response contains:
  - currency (EUR), route, purchaseDate (server-assigned as current date)
  - basePrice
  - taxRates (e.g., [{"name": "VAT", "rate": 21}])
  - items: itemized list with category (ADULT/CHILD/LUGGAGE), quantity, unitNet, tax, total
  - grandTotal

Notes
- Rounding: 2 decimals, HALF_UP, per line item.
- Taxes: additive (sum of rates applied to the net), applied to fares and luggage.
- Base price is read from classpath file base-prices.json. Default includes {"Vilnius, Lithuania": 10.0}
- Invalid input (e.g., missing passengers) results in HTTP 400.

Testing
- Unit tests validate the acceptance criteria and failure scenarios (unknown route, empty passengers, null passenger type).
- Integration tests exercise REST endpoint for both success and malformed payloads (expecting HTTP 400 on errors).
- Testcontainers: Not required for this assignment since there are no external services/databases. Can be added later if external deps are introduced.


### Mock Base Price API

- Endpoint: GET /mock/base-price
- Query params:
  - route (required) — bus terminal name, e.g., "Vilnius, Lithuania"
- Response example:

{
  "currency": "EUR",
  "route": "Vilnius, Lithuania",
  "basePrice": 10.00
}

- Notes:
  - Backed by the same BasePriceService used by the calculator, which reads from classpath base-prices.json.
  - If the route is unknown or missing, the service returns HTTP 400 via global error handler.


### API Documentation (Swagger / OpenAPI)

Once the application is running (default http://localhost:9010):
- Swagger UI: http://localhost:9010/swagger-ui/index.html
- OpenAPI JSON: http://localhost:9010/v3/api-docs
- OpenAPI YAML: http://localhost:9010/v3/api-docs.yaml

The documentation is generated automatically via springdoc-openapi and includes all REST endpoints and schemas. You can try requests directly from the Swagger UI.


### Docker & Docker Compose

Build and run with Docker (default port 9010):

- Build image: docker compose build
- Run: docker compose up -d
- Stop: docker compose down

Configure ports via docker-compose.yml (environment and mapping):

- Container port (Spring Boot): SERVER_PORT (default 9010)
- Host port: HOST_PORT (default 9010)

Examples:

- Change only host port (map host 8080 -> container 9010):
  HOST_PORT=8080 docker compose up -d
  # App will be available at http://localhost:8080

- Change container/server port and host port:
  SERVER_PORT=9090 HOST_PORT=9090 docker compose up -d
  # App will be available at http://localhost:9090

You can also pass JVM options via JAVA_OPTS env var (e.g., "-Xms256m -Xmx512m").
