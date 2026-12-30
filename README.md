# Quiz Microservices Platform

[![Java](https://img.shields.io/badge/Java-17-orange.svg?logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen.svg?logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-Gateway%20%7C%20Eureka%20%7C%20OpenFeign-blue.svg?logo=spring)](https://spring.io/projects/spring-cloud)
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-4.2-231F20.svg?logo=apachekafka)](https://kafka.apache.org/)
[![Redis](https://img.shields.io/badge/Redis-8-DC382D.svg?logo=redis)](https://redis.io/)
[![MySQL](https://img.shields.io/badge/MySQL-8.4-informational.svg?logo=mysql)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg?logo=docker)](https://docs.docker.com/compose/)

A quiz application built with **Spring Boot microservices**. Users open a quiz, submit answers and get a score.

- **Redis** caches quizzes, so a repeated request runs no database query.
- **Kafka** carries each score to a separate service, so scores are saved even if that service was down for a while.
- **Docker Compose** starts all 8 containers with one command.

---

## Architecture

```
                 Client (browser or Postman)
                              |
                              v
                  +-----------------------+
                  |  API Gateway   :8765  |   the only public entry point
                  +-----------+-----------+
                              |
              +---------------+----------------+
              | /quiz/create, get, submit      | /result/**
              v                                v
   +---------------------+          +---------------------+
   | Quiz Service  :8082 |          | Result Service :8083|
   +--+-------+-------+--+          +----+-----------+----+
      |       |       |                  ^           |
      |       |       |   quiz-submitted |           v
      |       |       +----> Kafka ------+     microResultdb
      |       |
      |       +--> Redis (cached quizzes)
      |       +--> microQuizdb
      |
      | OpenFeign
      v
   +------------------------+
   | Question Service :8081 |-----> microQuestiondb
   +------------------------+

   All services register with Eureka (Service Registry :8761) and find each other by name.
```

| Service | Port | What it does | Data |
|---|:---:|---|---|
| `api-gateway` | 8765 | Sends public requests to the right service | none |
| `quiz-service` | 8082 | Creates quizzes, returns questions, sends each score to Kafka | `microQuizdb`, Redis |
| `question-service` | 8081 | Owns the questions and the correct answers, calculates the score | `microQuestiondb` |
| `result-service` | 8083 | Reads scores from Kafka and saves them | `microResultdb` |
| `service-registry` | 8761 | Eureka server | none |

---

## Design decisions

### Caching with Redis

Opening a quiz with 10 questions ran 11 database queries. The questions rarely change, so `quiz-service` keeps a copy in Redis for 10 minutes with `@Cacheable`.

| | Without cache | With cache |
|---|:---:|:---:|
| Average response time | 32 ms | **12.5 ms** |
| Database queries for a repeated request | 11 | **0** |

*Measured on one laptop: 20 requests for a quiz with 10 questions.*

- **If Redis is down,** the service logs a warning and reads from MySQL. The request still succeeds.
- **When a question is updated,** `question-service` asks `quiz-service` to clear the cached quizzes, so users get the new text on the next request. If that call fails, the copy expires after 10 minutes.

### Saving scores with Kafka

After scoring, `quiz-service` publishes a `quiz-submitted` event. `result-service` reads it and saves the score. OpenFeign is used where the answer is needed immediately, and Kafka where the work can happen later.

| Test | Result |
|---|---|
| Stop `result-service`, submit 4 quizzes, start it again | All 4 scores saved |
| Send an event with an `eventId` that is already saved | Skipped, not saved twice |

### Keeping the answers private

- Quiz responses use `QuestionWrapper`, which does not contain the correct answer. Scoring happens on the server.
- The gateway uses an allow list. Only the quiz and result URLs are public, so the question endpoints, which include the answers, return 404 through the gateway.
- The other published ports are bound to `127.0.0.1`, so only the host machine can use them.

### Docker

- Each service has its own Dockerfile, and containers find each other by service name.
- Services that need MySQL, Redis or Kafka wait until it passes its health check.
- MySQL and Kafka data are kept in Docker volumes, so they survive when containers are removed.
- The database password comes from a `.env` file that is not stored in Git.

---

## How to start

You need **Java 17** and **Docker Desktop**.

**1. Build the JAR** in each of the five service folders (`service-registry`, `question-service`, `quiz-service`, `result-service`, `api-gateway`):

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

**3. Start everything:**

```bash
docker compose up -d --build
```

After about a minute, open the Eureka dashboard at http://localhost:8761. It should list `API-GATEWAY`, `QUIZ-SERVICE`, `QUESTION-SERVICE` and `RESULT-SERVICE`.

**Stop everything** (your data is kept):

```bash
docker compose down
```

---

## API

### Public, through the gateway (port 8765)

| Method | URL | What it does |
|---|---|---|
| POST | `/quiz/create` | Create a quiz from random questions of one category |
| GET | `/quiz/get/{id}` | Get the questions, without answers |
| POST | `/quiz/submit/{id}` | Submit answers and get the score |
| GET | `/result/quiz/{quizId}` | Get the saved scores of a quiz |

A quiz ID that does not exist returns **404** when you open or submit it.

### Local only (port 8081)

| Method | URL | What it does |
|---|---|---|
| POST | `/question/add` | Add a question |
| PUT | `/question/update/{id}` | Update a question and clear the cached quizzes. Send all fields |
| GET | `/question/allQuestions` | List all questions, with answers |

### Try it

The database starts empty, so add a question first.

```bash
# 1. Add a question (local port)
curl -X POST http://localhost:8081/question/add \
  -H "Content-Type: application/json" \
  -d '{
    "questionTitle": "Which keyword is used to inherit a class in Java?",
    "option1": "implements",
    "option2": "extends",
    "option3": "inherits",
    "option4": "super",
    "rightAnswer": "extends",
    "difficultylevel": "Easy",
    "category": "Java"
  }'

# 2. Create a quiz
curl -X POST http://localhost:8765/quiz/create \
  -H "Content-Type: application/json" \
  -d '{"categoryName": "Java", "numQuestions": 1, "title": "Java Basics"}'

# 3. Get the questions
curl http://localhost:8765/quiz/get/1

# 4. Submit an answer and get the score
curl -X POST http://localhost:8765/quiz/submit/1 \
  -H "Content-Type: application/json" \
  -d '[{"id": 1, "response": "extends"}]'

# 5. See the saved scores
curl http://localhost:8765/result/quiz/1
```

---

## Current limits and next steps

- **No login yet.** Anyone who can reach the gateway can create a quiz. Next: Spring Security with JWT.
- **An event can be lost** if Kafka is already down when `quiz-service` starts. Next: the outbox pattern.
- **An event that keeps failing is skipped** after 10 tries. Next: a dead letter topic.
- **One Kafka broker,** which is enough for local use only.

---

## Author

**Jayakrishna**: [GitHub](https://github.com/jayakrishna9655) | [jayakrishna96555@gmail.com](mailto:jayakrishna96555@gmail.com)
