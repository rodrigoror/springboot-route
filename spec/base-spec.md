| **Tech stack** | Spring Boot 4.x, Maven 3.9+, Java 21, Lombok, tools‑Jackson 3, JUnit 5, MockMvc |
| **Scope** | New routing module lives under `com.example.routing`; existing route‑management code remains unchanged. |
| **Non‑functional** | Efficient BFS on an in‑memory graph (< 300 nodes). Full test coverage. |

## 2️⃣ Architecture & Packages
```
src/main/java/com/example
 ├─ route                     ← existing code (unchanged)
 └─ routing                   ← **new** module
     ├─ model        – Country.java
     ├─ repository   – CountryRepository.java
     ├─ service      – RoutingService.java (BFS algorithm)
     ├─ controller   – RoutingController.java (REST endpoint)
     └─ exception    – RoutingException & GlobalExceptionHandler
```

## 3️⃣ Data – Country JSON
- **Source**: https://raw.githubusercontent.com/mledoze/countries/master/countries.json
- **Fields used**: `cca3` (String), `borders` (Array[String]), optional `name.common`
- **Loading**: Maven `dependency‑plugin` downloads the file into `src/main/resources/data/countries.json`; `CountryRepository` reads it at startup into a `Map<String,Country>`.

## 4️⃣ API – New Endpoint
```
GET /routing/{origin}/{destination}
```
| Success (200) | `{ "route": ["CZE","AUT","ITA"] }` |
| Failure (400) | `{ "error": "No land crossing found", "status":400, "timestamp":"2026‑05‑22T14:00:12.345Z" }` |

### Controller (generated)
```java
@RestController
@RequestMapping("/routing")
public class RoutingController {
    private final RoutingService routingService;
    public RoutingController(RoutingService routingService){ this.routingService = routingService; }
    @GetMapping("/{origin}/{destination}")
    public ResponseEntity<Map<String,List<String>>> getRoute(@PathVariable String origin,
                                                             @PathVariable String destination){
        List<String> route = routingService.findRoute(origin.toUpperCase(), destination.toUpperCase());
        return ResponseEntity.ok(Map.of("route", route));
    }
}
```

## 5️⃣ Algorithm – BFS (Shortest Path)
- Unweighted undirected graph where each country is a node and each border is an edge.
- Guarantees minimal number of border crossings.
- Complexity `O(V+E)` → negligible for ~250 countries.

## 6️⃣ Build – Maven Integration
Add the following to `pom.xml` (inside `<build><plugins>`):
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-dependency-plugin</artifactId>
    <version>3.5.0</version>
    <executions>
        <execution>
            <id>download-countries-json</id>
            <phase>process-resources</phase>
            <goals><goal>get</goal></goals>
            <configuration>
                <artifactItems>
                    <artifactItem>
                        <groupId>com.github.mledoze</groupId>
                        <artifactId>countries-json</artifactId>
                        <version>latest</version>
                        <type>json</type>
                        <outputDirectory>${project.basedir}/src/main/resources/data</outputDirectory>
                        <destFileName>countries.json</destFileName>
                        <url>https://raw.githubusercontent.com/mledoze/countries/master/countries.json</url>
                    </artifactItem>
                </artifactItems>
                <overWriteIfNewer>true</overWriteIfNewer>
            </configuration>
        </execution>
    </executions>
</plugin>
```
No extra dependencies required – Spring Boot 4 already brings `tools.jackson`.

## 7️⃣ Tests – Suite
### Unit (`RoutingServiceTest`)
- Valid path `CZE → ITA` → `["CZE","AUT","ITA"]`
- No path `USA → AUS` → throws `RoutingException`
- Unknown origin/destination → throws with appropriate message
- Same‑country → returns single‑element list
### Integration (`RoutingControllerTest`)
- `@WebMvcTest(RoutingController.class)` with `@MockitoBean RoutingService`
- Mock success and error scenarios, assert JSON payloads and HTTP status.
Run with `mvn test` → all 18 tests (including existing route tests) must pass.

## 8️⃣ Documentation – README Update
Add a *Land‑Border Routing Service* section (see spec‑kit for exact markdown). Keep the original route‑management description unchanged.

## 9️⃣ Deliverables
1. **Source code** – full Maven project with new `com.example.routing` packages and tests.
2. **README** – updated with build/run instructions, API description, and testing guide.
3. **Spec‑Kit** – this markdown file stored under `spec/spec‑kit.md`.

---
*End of Spec‑Kit*
