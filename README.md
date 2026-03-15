# Tax Optimization Calculation Microservice

Microservice that simulates tax calculation scenarios and returns optimized tax strategies based on fiscal rules fetched from the Public Data Service.

## Architecture

**Hexagonal Architecture** with three layers:

```
domain/          Pure business logic, no framework dependencies
  model/         FinancialProfile, TaxScenario, TaxStrategy, OptimizationResult, FiscalRule
  service/       TaxOptimizer — core optimization engine
  port/in/       SimulateTaxUseCase
  port/out/      FiscalRuleProvider, SimulationRepository

application/     Use case orchestration
  SimulateTaxService

infrastructure/  Adapters (REST, persistence, external clients)
  adapter/in/    TaxOptimizationController (REST API)
  adapter/out/   PostgreSQL persistence, Public Data Service REST client
  config/        Spring beans, security
```

## Features

| Feature | Description |
|---|---|
| **Student Tax Exemption** | Exempts first portion of income from taxation |
| **Wealth Tax Simulation** | Applies wealth tax above configurable threshold with cap |
| **Innovation Company Reduction** | Tax reduction for employees of innovation-certified companies |
| **Scenario Comparison** | Compares current tax vs all optimized strategies |
| **Dependent Deduction** | Per-dependent deduction with configurable cap |

## Tech Stack

- Java 21, Spring Boot 3.4
- PostgreSQL + Flyway migrations
- Spring Security (stateless)
- OpenAPI / Swagger UI
- H2 for tests

## API

### POST /api/v1/tax/simulations
Simulate tax optimization for a financial profile.

**Request:**
```json
{
  "taxpayerId": "TX-001",
  "annualIncome": 60000,
  "totalAssets": 500000,
  "isStudent": true,
  "worksForInnovationCompany": false,
  "taxResidenceCountry": "FR",
  "dependents": 2
}
```

**Response (201):**
```json
{
  "scenarioId": "uuid",
  "taxpayerId": "TX-001",
  "currentStrategy": { "name": "Standard", "totalTax": 18000, ... },
  "optimizedStrategy": { "name": "Student Exemption", "totalTax": 13500, ... },
  "alternativeStrategies": [...],
  "totalSavings": 4500,
  "savingsPercentage": 25.00
}
```

### GET /api/v1/tax/simulations/{scenarioId}
Retrieve a previous simulation by ID.

### GET /api/v1/tax/simulations?taxpayerId=TX-001
List all simulations for a taxpayer.

## Running

### Prerequisites
- Java 21+
- PostgreSQL
- Public Data Service running on port 8082

### Local
```bash
# Set environment variables or use defaults
export DB_HOST=localhost DB_PORT=5432 DB_NAME=tax_optimization
export DB_USERNAME=postgres DB_PASSWORD=postgres
export PUBLICDATA_SERVICE_URL=http://localhost:8082

./mvnw spring-boot:run
```

### Docker
```bash
docker build -t tax-optimization-service .
docker run -p 8083:8083 \
  -e DB_HOST=host.docker.internal \
  -e PUBLICDATA_SERVICE_URL=http://host.docker.internal:8082 \
  tax-optimization-service
```

### Tests
```bash
./mvnw test
```

## Configuration

| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | 8083 | Server port |
| `DB_HOST` | localhost | PostgreSQL host |
| `DB_PORT` | 5432 | PostgreSQL port |
| `DB_NAME` | tax_optimization | Database name |
| `DB_USERNAME` | postgres | Database user |
| `DB_PASSWORD` | postgres | Database password |
| `PUBLICDATA_SERVICE_URL` | http://localhost:8082 | Public Data Service URL |
