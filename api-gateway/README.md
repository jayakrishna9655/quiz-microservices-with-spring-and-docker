# 🌐 API Gateway Microservice

[![Java](https://img.shields.io/badge/Java-17-orange.svg?logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x%20%2F%204.x-brightgreen.svg?logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-Gateway%20WebFlux-blue.svg?logo=spring)](https://spring.io/projects/spring-cloud-gateway)
[![Eureka Client](https://img.shields.io/badge/Netflix-Eureka%20Client-red.svg)](https://cloud.spring.io/spring-cloud-netflix/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

A robust, reactive **API Gateway** built with **Spring Cloud Gateway (WebFlux)** and **Netflix Eureka Client** for a Microservices Quiz Application. It serves as the single entry point for all client requests, routing traffic dynamically with load balancing to backend microservices.

---

## 🏛 Architecture Diagram

```
                              ┌───────────────────────────────────┐
                              │     Service Registry (Eureka)     │
                              │           (Port: 8761)            │
                              └─────────────────┬─────────────────┘
                                                ▲
                       Registers & Discovers    │
                                                ▼
┌──────────────┐           ┌─────────────────────────────────────────┐
│              │           │               API Gateway               │
│ Client / Web │ ────────> │              (Port: 8765)               │
│  / Postman   │           │      (Spring Cloud Gateway + LB)        │
└──────────────┘           └────────────┬───────────────────┬────────┘
                                        │                   │
                        Routes /quiz/** │                   │ Routes /question/**
                         (lb://QUIZ-SERVICE)                │  (lb://QUESTION-SERVICE)
                                        ▼                   ▼
                     ┌───────────────────────┐   ┌───────────────────────┐
                     │     Quiz Service      │   │   Question Service    │
                     │     (Port: 8082)      │   │     (Port: 8081)      │
                     └───────────────────────┘   └───────────────────────┘
```

---

## ✨ Key Features

- **Single Entry Point**: Unified gateway listening on port `8765` for all downstream services.
- **Reactive & Non-Blocking**: Built on top of Spring WebFlux and Project Reactor for high-throughput, asynchronous request processing.
- **Dynamic Service Discovery**: Integrates with Eureka Server (`SERVICE-REGISTRY:8761`) to locate microservice instances dynamically without hardcoded URLs.
- **Client-Side Load Balancing**: Uses `spring-cloud-starter-loadbalancer` (`lb://...`) to distribute traffic across multiple service replicas.
- **Type-Safe Java DSL Routing**: Configured via `RouteLocatorBuilder` for compile-time safety and reliable route registration.
- **Flexible Path Matching**: Supports both clean direct routes (`/quiz/**`, `/question/**`) and prefixed routes (`/quiz-service/**`, `/QUIZ-SERVICE/**`).

---

## 🛠 Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot & Spring Cloud Gateway (WebFlux / Reactor Netty)
- **Service Discovery:** Spring Cloud Netflix Eureka Client
- **Load Balancing:** Spring Cloud LoadBalancer
- **Build Tool:** Apache Maven

---

## 🗺 Route Mappings

| Request Path Pattern | Target Service | Discovery URI | Strip Prefix | Sample Endpoints |
| :--- | :--- | :--- | :---: | :--- |
| `/quiz/**` | **Quiz Service** | `lb://QUIZ-SERVICE` | No | `GET http://localhost:8765/quiz/get/{id}`<br>`POST http://localhost:8765/quiz/create`<br>`POST http://localhost:8765/quiz/submit/{id}` |
| `/question/**` | **Question Service** | `lb://QUESTION-SERVICE` | No | `GET http://localhost:8765/question/allQuestions`<br>`GET http://localhost:8765/question/category/{category}`<br>`POST http://localhost:8765/question/add` |
| `/quiz-service/**`<br>`/QUIZ-SERVICE/**` | **Quiz Service** | `lb://QUIZ-SERVICE` | Yes (`1`) | `GET http://localhost:8765/quiz-service/quiz/get/{id}`<br>`GET http://localhost:8765/QUIZ-SERVICE/quiz/get/{id}` |
| `/question-service/**`<br>`/QUESTION-SERVICE/**` | **Question Service** | `lb://QUESTION-SERVICE` | Yes (`1`) | `GET http://localhost:8765/question-service/question/allQuestions`<br>`GET http://localhost:8765/QUESTION-SERVICE/question/allQuestions` |

---

## ⚙️ Configuration

### `application.properties`
Located at `src/main/resources/application.properties`:

```properties
# Application Identifier
spring.application.name=API-GATEWAY
server.port=8765

# Eureka Service Discovery Configuration
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
eureka.instance.prefer-ip-address=true

# Logging
logging.level.org.springframework.cloud.gateway=DEBUG
logging.level.org.springframework.cloud.loadbalancer=DEBUG
```

### Route Configuration (`ApiGatewayApplication.java`)
```java
@Bean
public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
    return builder.routes()
            // Direct routes
            .route("quiz-service", r -> r.path("/quiz/**")
                    .uri("lb://QUIZ-SERVICE"))
            .route("question-service", r -> r.path("/question/**")
                    .uri("lb://QUESTION-SERVICE"))
            // Prefixed routes for quiz-service
            .route("quiz-service-lower", r -> r.path("/quiz-service/**")
                    .filters(f -> f.stripPrefix(1))
                    .uri("lb://QUIZ-SERVICE"))
            .route("quiz-service-upper", r -> r.path("/QUIZ-SERVICE/**")
                    .filters(f -> f.stripPrefix(1))
                    .uri("lb://QUIZ-SERVICE"))
            // Prefixed routes for question-service
            .route("question-service-lower", r -> r.path("/question-service/**")
                    .filters(f -> f.stripPrefix(1))
                    .uri("lb://QUESTION-SERVICE"))
            .route("question-service-upper", r -> r.path("/QUESTION-SERVICE/**")
                    .filters(f -> f.stripPrefix(1))
                    .uri("lb://QUESTION-SERVICE"))
            .build();
}
```

---

## 🚀 Getting Started

### Prerequisites
- **JDK 17** installed and configured (`JAVA_HOME`)
- **Maven 3.8+**
- **MySQL Database** running locally for Question & Quiz services

### Startup Sequence
To ensure smooth service discovery and routing, start the microservices in the following order:

1. **`SERVICE-REGISTRY`** (Eureka Server) — Port `8761`
   ```bash
   cd service-registry
   ./mvnw spring-boot:run
   ```
2. **`QUESTION-SERVICE`** — Port `8081`
   ```bash
   cd question-service
   ./mvnw spring-boot:run
   ```
3. **`QUIZ-SERVICE`** — Port `8082`
   ```bash
   cd quiz-service
   ./mvnw spring-boot:run
   ```
4. **`API-GATEWAY`** — Port `8765`
   ```bash
   cd api-gateway
   ./mvnw spring-boot:run
   ```

Verify all microservices are registered by opening the Eureka Dashboard at **http://localhost:8761/**.

---

## 🧪 Testing Endpoints via API Gateway

### 1. Question Service Endpoints
```bash
# Get all questions
curl -X GET http://localhost:8765/question/allQuestions

# Get questions by category
curl -X GET http://localhost:8765/question/category/Java
```

### 2. Quiz Service Endpoints
```bash
# Create a new quiz
curl -X POST http://localhost:8765/quiz/create \
  -H "Content-Type: application/json" \
  -d '{
    "categoryName": "Java",
    "numQuestions": 5,
    "title": "Java Basics Quiz"
  }'

# Fetch quiz questions by quiz ID
curl -X GET http://localhost:8765/quiz/get/1

# Submit quiz responses and calculate score
curl -X POST http://localhost:8765/quiz/submit/1 \
  -H "Content-Type: application/json" \
  -d '[
    {"id": 1, "response": "Object-Oriented"},
    {"id": 2, "response": "Bytecode"}
  ]'
```

---

## 📂 Project Structure

```
api-gateway/
├── src/
│   ├── main/
│   │   ├── java/com/jai/api_gateway/
│   │   │   └── ApiGatewayApplication.java   # Main entry point & RouteLocator config
│   │   └── resources/
│   │       └── application.properties       # Gateway & Eureka configurations
│   └── test/
│       └── java/com/jai/api_gateway/
│           └── ApiGatewayApplicationTests.java
├── pom.xml                                  # Maven dependencies & plugins
└── README.md                                # Project documentation
```

---

## 📄 License
This project is open source and available under the [MIT License](LICENSE).
