# 🚀 Distributed Microservices Quiz Platform

[![Java](https://img.shields.io/badge/Java-17-orange.svg?logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen.svg?logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-Gateway%20%7C%20Eureka%20%7C%20OpenFeign-blue.svg?logo=spring)](https://spring.io/projects/spring-cloud)
[![MySQL](https://img.shields.io/badge/MySQL-8.4-informational.svg?logo=mysql)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg?logo=docker)](https://docs.docker.com/compose/)
[![Author](https://img.shields.io/badge/Author-Jayakrishna-purple.svg)](https://github.com/jayakrishna9655)

A quiz application built with **Spring Boot microservices**, **Java 17** and **MySQL**. It uses Eureka for service discovery, Spring Cloud Gateway as the single entry point and OpenFeign for calls between services. **Docker Compose** starts MySQL and all four services with one command.

---

## 🏛 System Architecture Overview

```
                               ┌─────────────────────────────────────────┐
                               │       Service Registry (Eureka)         │
                               │             (Port: 8761)                │
                               └───────────────────┬─────────────────────┘
                                                   ▲
                         Registers & Discovers     │
                                                   ▼
┌──────────────────┐           ┌─────────────────────────────────────────┐
│                  │           │               API Gateway               │
│   Web Client /   │ ────────> │              (Port: 8765)               │
│ Postman Requests │           │      (Spring Cloud Gateway + Netty)     │
└──────────────────┘           └────────────┬───────────────────┬────────┘
                                            │                   │
                            Routes /quiz/** │                   │ Routes /question/**
                             (lb://QUIZ-SVC)│                   │  (lb://QUESTION-SVC)
                                            ▼                   ▼
                                ┌───────────────────────┐   ┌───────────────────────┐
                                │     Quiz Service      │   │   Question Service    │
                                │     (Port: 8082)      │   │     (Port: 8081)      │
                                └───────────┬───────────┘   └───────────┬───────────┘
                                            │                           │
                   OpenFeign Declarative RPC│◄──────────────────────────┘
                    (/generate, /getScore)  │
                                            ▼                           ▼
                                ┌───────────────────────┐   ┌───────────────────────┐
                                │     microQuizdb       │   │    microQuestiondb    │
                                │    (MySQL Database)   │   │   (MySQL Database)    │
                                └───────────────────────┘   └───────────────────────┘
```

---

## 📦 Microservices Breakdown

| # | Service Name | Port | Primary Responsibility | Key Technologies | Database |
|---|--------------|:----:|------------------------|------------------|----------|
| 1 | **`service-registry`** | `8761` | Dynamic service registration & cluster health tracking | Spring Cloud Netflix Eureka Server | In-Memory Registry |
| 2 | **`api-gateway`** | `8765` | Unified ingress reverse proxy, path rewriting, client-side load balancing | Spring Cloud Gateway, WebFlux, Reactor Netty | Stateless |
| 3 | **`quiz-service`** | `8082` | Quiz domain orchestration, candidate quiz lifecycle, score delegation | Spring Boot, Spring Data JPA, OpenFeign | `microQuizdb` (MySQL) |
| 4 | **`question-service`**| `8081` | Question bank domain owner, random SQL selection, DTO data masking, grading engine | Spring Boot, Spring Data JPA, Hibernate | `microQuestiondb` (MySQL) |

---

## 🔑 Key Engineering & Architectural Highlights

1. **Database-Per-Service Pattern:**
   - `quiz-service` owns `microQuizdb` and only stores quiz metadata and integer question IDs.
   - `question-service` owns `microQuestiondb` and manages the authoritative question bank.
   - Zero shared tables or cross-database foreign key constraints.

2. **DTO Pattern for Quiz Questions:**
   - The quiz endpoints never return the right answer to the user.
   - When quiz candidates fetch questions (`GET /quiz/get/{id}`), `question-service` produces `QuestionWrapper` DTO projections with the correct answer stripped.
   - Evaluation is executed entirely server-side via `POST /question/getScore`.

3. **Reactive Non-Blocking Gateway:**
   - Asynchronous routing with Spring Cloud Gateway and Project Reactor Netty.
   - Dynamic Java DSL route definitions via `RouteLocatorBuilder` with `stripPrefix(1)` support.

4. **Dynamic Discovery & Declarative RPC:**
   - Services discover each other dynamically via Eureka without hardcoded hostnames or IPs.
   - Quiz service communicates with Question service via clean `@FeignClient("QUESTION-SERVICE")` interfaces.

5. **Docker Compose Setup:**
   - Each service has its own Dockerfile, and containers find each other by service name.
   - `question-service` and `quiz-service` wait until MySQL passes its health check.
   - Data is kept in a Docker volume, so it survives when containers are removed.
   - The database password comes from a `.env` file that is not stored in Git.

---

## 🚦 How to Start

You need **Java 17** and **Docker Desktop**.

**1. Build the JAR** in each of the four service folders (`service-registry`, `question-service`, `quiz-service`, `api-gateway`):

```bash
# Windows
.\mvnw.cmd clean package -DskipTests

# macOS or Linux
sh mvnw clean package -DskipTests
```

**2. Create a file named `.env`** in the main folder:

```
DB_PASSWORD=choose_a_password
```

**3. Start MySQL and all four services:**

```bash
docker compose up -d --build
```

After about a minute, open the **Eureka Dashboard** at http://localhost:8761. It should list `API-GATEWAY`, `QUIZ-SERVICE` and `QUESTION-SERVICE`.

**Stop everything** (your data is kept):

```bash
docker compose down
```

---

## 🧪 Sample End-to-End API Requests

All requests are routed through the unified **API Gateway on Port 8765**:

### 1. Add a Question
The database starts empty, so add at least one question first.
```bash
curl -X POST http://localhost:8765/question/add \
  -H "Content-Type: application/json" \
  -d '{
    "questionTitle": "Which keyword is used to inherit a class?",
    "option1": "implements",
    "option2": "extends",
    "option3": "inherits",
    "option4": "super",
    "rightAnswer": "extends",
    "difficultylevel": "Easy",
    "category": "Java"
  }'
```

### 2. Create a Quiz
```bash
curl -X POST http://localhost:8765/quiz/create \
  -H "Content-Type: application/json" \
  -d '{
    "categoryName": "Java",
    "numQuestions": 1,
    "title": "Java Basics"
  }'
```

### 3. Get the Quiz Questions (Without Answers)
```bash
curl http://localhost:8765/quiz/get/1
```

### 4. Submit Answers and Get the Score
```bash
curl -X POST http://localhost:8765/quiz/submit/1 \
  -H "Content-Type: application/json" \
  -d '[{"id": 1, "response": "extends"}]'
```

---

## 👨‍💻 Author & Contact

- **Jayakrishna (Jai)** — Backend & Java Microservices Engineer
- **GitHub:** [@jayakrishna9655](https://github.com/jayakrishna9655)
- **Email:** [jayakrishna96555@gmail.com](mailto:jayakrishna96555@gmail.com)
- **Repository:** [quiz-microservices-with-spring-and-docker](https://github.com/jayakrishna9655/quiz-microservices-with-spring-and-docker)
