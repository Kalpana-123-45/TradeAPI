# Trade Opportunities API — Java / Spring Boot

A production-ready **Spring Boot 3.2** service that analyses Indian market sectors
and returns structured Markdown trade-opportunity reports powered by
**Google Gemini AI** and **live DuckDuckGo web search**.

---

## Features

| Feature | Implementation |
|---|---|
| Core endpoint | `GET /analyze/{sector}` |
| Authentication | JWT bearer token — `POST /auth/token` (guest auth) |
| Rate limiting | Bucket4j sliding-window — 10 req / 60 s per IP |
| Session tracking | In-memory `ConcurrentHashMap` per-session log |
| Response caching | In-memory TTL cache (1 hour) |
| AI analysis | Google Gemini 1.5 Flash (template fallback if no key) |
| Web search | DuckDuckGo HTML scrape — no API key needed |
| Input validation | Jakarta Bean Validation + regex pattern |
| API documentation | Springdoc OpenAPI → Swagger UI at `/docs` |
| Tests | JUnit 5 + MockMvc integration & unit tests |

---

## Project Structure

```
src/
├── main/java/com/tradeapi/
│   ├── TradeOpportunitiesApiApplication.java   ← Entry point
│   ├── config/
│   │   ├── AppConfig.java          ← RestTemplate, ObjectMapper beans
│   │   ├── OpenApiConfig.java      ← Swagger / bearer-auth setup
│   │   └── SecurityConfig.java     ← Spring Security filter chain
│   ├── controller/
│   │   ├── AnalyzeController.java  ← GET /analyze/{sector}  ★ CORE
│   │   ├── AuthController.java     ← POST /auth/token
│   │   ├── HealthController.java   ← GET / and GET /health
│   │   └── GlobalExceptionHandler.java
│   ├── middleware/
│   │   ├── JwtAuthFilter.java      ← JWT bearer validation
│   │   ├── RateLimitFilter.java    ← Bucket4j rate limiter
│   │   └── RequestLoggingFilter.java
│   ├── model/
│   │   ├── AnalysisResponse.java
│   │   ├── SearchResult.java
│   │   ├── TokenResponse.java
│   │   └── ErrorResponse.java
│   ├── service/
│   │   ├── AiAnalysisService.java  ← Gemini API client
│   │   └── SearchService.java      ← DuckDuckGo scraper
│   └── util/
│       ├── InMemoryCache.java      ← TTL cache
│       ├── JwtUtil.java            ← JWT sign / verify
│       └── SessionStore.java       ← Session tracking
└── test/java/com/tradeapi/
    ├── controller/AnalyzeControllerTest.java   ← MockMvc integration tests
    ├── service/AiAnalysisServiceTest.java
    └── util/{JwtUtilTest, InMemoryCacheTest, SessionStoreTest}.java
```

---

## Prerequisites

| Tool | Version |
|---|---|
| Java | 17 or higher |
| Maven | 3.8 or higher |

---

## Setup & Run

### 1. Clone the project
```bash
git clone <repo-url>
cd trade-api-java
```

### 2. Set environment variables
```bash
# Required for live AI analysis — free key at https://aistudio.google.com/app/apikey
export GEMINI_API_KEY=your_gemini_key_here
```
> Without a Gemini key the API still works — it returns a high-quality template report.

### 3. Run the server
```bash
mvn spring-boot:run
```
Server starts at **http://localhost:8080**

### 4. Run tests
```bash
mvn test
```

### 5. Build a fat JAR
```bash
mvn clean package -DskipTests
java -jar target/trade-opportunities-api-1.0.0.jar
```

---

## API Usage

### Step 1 — Get a token
```bash
curl -X POST http://localhost:8080/auth/token
```
```json
{
  "access_token": "eyJhbGciOiJIUzI1NiJ9...",
  "token_type": "bearer",
  "expires_in_hours": 24
}
```

### Step 2 — Analyse a sector (JSON)
```bash
curl -H "Authorization: Bearer eyJ..." \
     http://localhost:8080/analyze/pharmaceuticals
```

### Step 3 — Get plain Markdown
```bash
curl -H "Authorization: Bearer eyJ..." \
     "http://localhost:8080/analyze/technology?format=markdown"
```

### Step 4 — Save report to file
```bash
curl -H "Authorization: Bearer eyJ..." \
     "http://localhost:8080/analyze/agriculture?format=markdown" \
     -o agriculture_report.md
```

### Optional — pass session ID
```bash
curl -H "Authorization: Bearer eyJ..." \
     -H "X-Session-ID: my-app-session-123" \
     http://localhost:8080/analyze/renewable-energy
```

---

## Sample Response (JSON)
```json
{
  "sector": "pharmaceuticals",
  "session_id": "a1b2c3d4-...",
  "generated_at": "2024-11-15T10:30:00Z",
  "report_markdown": "# Trade Opportunities Report: Pharmaceuticals...",
  "cached": false
}
```

---

## Security

| Layer | Detail |
|---|---|
| **Authentication** | All `/analyze/*` require `Authorization: Bearer <jwt>` |
| **JWT** | HS256, 24-hour expiry, signed with configurable secret |
| **Input validation** | Regex `^[a-zA-Z][a-zA-Z\s\-]{1,49}$` — rejects injections |
| **Rate limiting** | Bucket4j: 10 req/60 s per IP; returns `429` + `Retry-After` |
| **Error handling** | All exceptions caught by `GlobalExceptionHandler` |
| **CSRF** | Disabled (stateless JWT API) |

---

## Configuration (`application.properties`)

| Property | Default | Description |
|---|---|---|
| `gemini.api.key` | `""` | Set via `GEMINI_API_KEY` env var |
| `jwt.secret` | `change-me-...` | Override in production |
| `jwt.expiration.hours` | `24` | JWT lifetime |
| `rate.limit.max-requests` | `10` | Requests per window |
| `rate.limit.window-seconds` | `60` | Rate limit window |
| `cache.ttl.seconds` | `3600` | Cache TTL (1 hour) |
| `server.port` | `8080` | HTTP port |

---

## API Docs (Swagger UI)
Open **http://localhost:8080/docs** in your browser.

1. Click `POST /auth/token` → **Try it out** → **Execute**
2. Copy the `access_token` value
3. Click **Authorize** (top right) → paste token → **Authorize**
4. Now try `GET /analyze/{sector}`

---

## Supported Sectors (examples)
`pharmaceuticals` · `technology` · `agriculture` · `textiles` · `automotive` ·
`chemicals` · `electronics` · `energy` · `fintech` · `food processing` ·
`healthcare` · `infrastructure` · `manufacturing` · `renewable energy` ·
`telecommunications` · `defence`

Any valid string matching `^[a-zA-Z][a-zA-Z\s\-]{1,49}$` is accepted.
