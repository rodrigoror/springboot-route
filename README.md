# Springboot Route

A Spring Boot service with two modules:

1. **Route Management** — CRUD for named routes (existing)
2. **Land-Border Routing** — calculates the shortest land-border path between any two countries using BFS

## Prerequisites

- **Java 21**
- **Maven 3.9+**

## Build & Run

```bash
# Build and run tests
mvn clean test

# Start the application
mvn spring-boot:run
```

The server starts on `http://localhost:8080`.

## API — Land-Border Routing

### `GET /routing/{origin}/{destination}`

Returns the shortest sequence of border crossings between two countries, identified by their ISO 3166-1 alpha-3 codes (`cca3`).

**Success (200):**
```bash
curl http://localhost:8080/routing/CZE/ITA
```
```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

**No land crossing (400):**
```bash
curl http://localhost:8080/routing/USA/AUS
```
```json
{
  "error": "No land crossing found",
  "status": 400,
  "timestamp": "2026-05-22T20:00:00.000Z"
}
```

## Data Source

Country data is loaded from [`countries.json`](https://raw.githubusercontent.com/mledoze/countries/master/countries.json), bundled in `src/main/resources/data/`.

## Testing

```bash
mvn clean test
```

The test suite includes:
- **RoutingServiceTest** — unit tests for the BFS algorithm (valid path, no path, unknown codes, same country)
- **RoutingControllerTest** — integration tests (`@WebMvcTest`) for the REST endpoint (200/400 scenarios)
- **RouteControllerTest** — integration tests for the route management CRUD API
- **RouteServiceTest** — unit tests for route management business logic
