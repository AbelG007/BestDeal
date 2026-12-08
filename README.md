# BestDeal

Compare live prices across Indian stores and see which product fits better.

[![Java](https://img.shields.io/badge/Java-21-2C6B4A?style=flat&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?style=flat&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-2.1.0-6DB33F?style=flat&logo=spring&logoColor=white)](https://spring.io/projects/spring-ai)
[![Gemini](https://img.shields.io/badge/Gemini-3.5%20Flash%20Lite-8E75B2?style=flat&logo=google&logoColor=white)](https://ai.google.dev/)
[![Docker](https://img.shields.io/badge/Docker-Java%2021-2496ED?style=flat&logo=docker&logoColor=white)](https://docs.docker.com/)

![BestDeal comparison page](docs/ui.png)

You describe two products. BestDeal asks Gemini to look up current Indian store prices, then the page draws comparison levels, price bars, and a short written recommendation.

## Architecture

```mermaid
flowchart TD
    UI[Browser] -->|POST /api/compare| API[ComparisonController]
    API --> SVC[ProductComparisonService]
    SVC --> LLM[Gemini via Spring AI]
    LLM -->|searchProductPrices for each product| TOOL[ProductSearchTools, 30 min cache]
    TOOL --> SERPER[Serper Shopping, India, INR]
    SERPER --> TOOL
    TOOL --> LLM
    LLM -->|markdown answer and scores| UI
    UI --> VIEW[Level bars, price bars, written comparison]
```

`ProductSearchTools` calls Serper's shopping search with `gl=in` and keeps the top listings for 30 minutes. The model may use only those prices and links. The page hides the score block and turns it into the level chart. Price bars come from the price table in the answer.

## Run

Java 21. Set both keys, then start the app. It listens on port 8080.

```bash
export GEMINI_API_KEY=your-key
export SERPER_API_KEY=your-key
./mvnw spring-boot:run
```

On Windows:

```powershell
$env:GEMINI_API_KEY = "your-key"
$env:SERPER_API_KEY = "your-key"
.\mvnw.cmd spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080).

### Compare API

`POST /api/compare`

```json
{ "query": "Sony WH-1000XM5 vs Bose QC Ultra for travel" }
```

```json
{ "recommendation": "..." }
```

### Docker

```bash
docker build -t bestdeal .
docker run --rm -p 8080:8080 \
  -e GEMINI_API_KEY \
  -e SERPER_API_KEY \
  bestdeal
```

### Tests

```bash
./mvnw test
```

Copyright © 2026 aG
