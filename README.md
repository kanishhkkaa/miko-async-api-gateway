# Async API Gateway — Vert.x

A lightweight API gateway built with Java and Vert.x that calls two external
APIs in parallel and returns a combined JSON response.

## What it does

Hitting `/aggregate` triggers two simultaneous HTTP calls:
- `GET https://jsonplaceholder.typicode.com/posts/1` → extracts title
- `GET https://jsonplaceholder.typicode.com/users/1` → extracts name

Both run in parallel using `CompositeFuture.all()`. Response looks like:

```json
{
  "post_title": "...",
  "author_name": "..."
}
```

## Stack
- Java 21
- Vert.x 4.5.1 (Web, WebClient, CircuitBreaker)
- JUnit 5 + Vert.x JUnit5
- Maven

## Run locally

```bash
# clone and open in IntelliJ, then run Main.java
# or from terminal:
mvn compile exec:java -Dexec.mainClass="com.example.Main"
```

Then open: `http://localhost:8080/aggregate`

## Tests

```bash
mvn test
```