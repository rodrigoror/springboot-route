# Test Scenarios Specification

## 📖 Overview
This document expands the **Tests – Suite** section from `base‑spec.md` into a concrete, BDD‑styled specification. It defines the **user journeys** that the routing API must support and provides **Gherkin feature files** for both unit‑level service tests and integration‑level controller tests. The intent is to give developers, QA engineers, and stakeholders an unambiguous, executable description of the required behaviour.

---

## 🎯 Goal
- Validate the **RoutingService** algorithm (BFS) works for all edge‑cases.
- Verify the **RoutingController** correctly maps HTTP requests/responses and handles error conditions.
- Keep the spec in sync with the implementation described in `base‑spec.md`.

---

## 👤 User Journeys
### Journey 1 – Successful Route Retrieval
1. **Actor**: API consumer (could be a UI, another service, or a CLI).
2. **Pre‑condition**: The service is running and the country graph is loaded from `countries.json`.
3. **Action**: `GET /routing/{origin}/{destination}` where both *origin* and *destination* exist and are connected by land borders.
4. **Result**: HTTP 200 with JSON payload containing the ordered list of ISO‑3166‑3 country codes representing the shortest land‑border path.

### Journey 2 – No Land‑Border Path Exists
1. **Actor**: API consumer.
2. **Pre‑condition**: Service is running.
3. **Action**: Request a route between two countries that are not connected by any land borders (e.g., `USA` → `AUS`).
4. **Result**: HTTP 400 with an error message `"No land crossing found"`.

### Journey 3 – Invalid or Unknown Country Codes
1. **Actor**: API consumer.
2. **Pre‑condition**: Service is running.
3. **Action**: Provide an *origin* or *destination* that does not exist in the dataset (e.g., `XYZ`).
4. **Result**: HTTP 400 with a descriptive error indicating the unknown code.

### Journey 4 – Identical Origin and Destination
1. **Actor**: API consumer.
2. **Pre‑condition**: Service is running.
3. **Action**: Request a route where *origin* equals *destination* (e.g., `FRA` → `FRA`).
4. **Result**: HTTP 200 with a JSON payload containing a single‑element list `["FRA"]`.

---

## 🧪 BDD Scenarios (Gherkin)
### Feature: Routing Service – Business Logic
```gherkin
Feature: Compute shortest land‑border route between two countries
  As a routing service
  I want to calculate the minimal number of border crossings between any two countries
  So that API consumers receive the most efficient path.

  Background:
    Given the country graph is loaded from "countries.json"

  Scenario: Find route between two directly connected countries
    Given a country "CZE" with border "AUT"
    And a country "AUT" with border "ITA"
    When I request a route from "CZE" to "ITA"
    Then the service returns the path ["CZE", "AUT", "ITA"]
    And the response status is SUCCESS

  Scenario: Find route when no land border path exists
    Given a country "USA" with no borders to "AUS"
    When I request a route from "USA" to "AUS"
    Then the service throws a RoutingException with message "No land crossing found"

  Scenario: Handle unknown origin country code
    When I request a route from "XYZ" to "FRA"
    Then the service throws a RoutingException with message "Unknown country code: XYZ"

  Scenario: Handle unknown destination country code
    When I request a route from "FRA" to "ABC"
    Then the service throws a RoutingException with message "Unknown country code: ABC"

  Scenario: Origin and destination are the same country
    When I request a route from "DEU" to "DEU"
    Then the service returns the path ["DEU"]
    And the response status is SUCCESS
```

### Feature: Routing Controller – HTTP API
```gherkin
Feature: Expose routing functionality via REST endpoint
  As a client of the routing service
  I want to call a HTTP GET endpoint
  So that I can retrieve routing information in JSON format.

  Background:
    Given the RoutingService bean is available
    And the application is started on port 8080

  Scenario: Successful HTTP request for a valid route
    Given the service will return the path ["CZE", "AUT", "ITA"] for origin "CZE" and destination "ITA"
    When I send a GET request to "/routing/CZE/ITA"
    Then the response status is 200
    And the response body matches:
      """
      { "route": ["CZE", "AUT", "ITA"] }
      """

  Scenario: HTTP request where no route exists
    Given the service will throw RoutingException with message "No land crossing found" for origin "USA" and destination "AUS"
    When I send a GET request to "/routing/USA/AUS"
    Then the response status is 400
    And the response body contains "No land crossing found"

  Scenario: HTTP request with an unknown country code
    Given the service will throw RoutingException with message "Unknown country code: XYZ" for origin "XYZ" and destination "FRA"
    When I send a GET request to "/routing/XYZ/FRA"
    Then the response status is 400
    And the response body contains "Unknown country code: XYZ"

  Scenario: HTTP request where origin equals destination
    Given the service will return the path ["FRA"] for origin "FRA" and destination "FRA"
    When I send a GET request to "/routing/FRA/FRA"
    Then the response status is 200
    And the response body matches:
      """
      { "route": ["FRA"] }
      """
```

---

## ✅ Acceptance Criteria
- All scenarios above are implemented as JUnit 5 tests (`RoutingServiceTest`, `RoutingControllerTest`).
- Tests achieve **100 % branch coverage** for the service and **>=90 % line coverage** for the controller.
- Running `mvn test` passes without failures.
- The BDD feature files are stored under `src/test/resources/features/` and can be executed with Cucumber‑JVM if desired.

---

*Generated from the `base-spec.md` specification on **2026‑05‑22**.*
