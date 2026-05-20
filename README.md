# Async API Gateway — Vert.x
A lightweight API gateway built with java and vert.x that calls two external
apis in parallel and returns a combined json response.

## What it does
Hitting `/aggregate` triggers two simultaneous HTTP calls:
- `GET https://jsonplaceholder.typicode.com/posts/1` → extracts title
- `GET https://jsonplaceholder.typicode.com/users/1` → extracts name
- both run in parallel using `CompositeFuture.all()`. Response looks like:

```json
{
  "post_title": "...",
  "author_name": "..."
}
```
## Stack
- java 21
- vert.x 4.5.1 (Web, WebClient, CircuitBreaker)
- JUnit 5 + Vert.x JUnit5
- maven
## Run locally
```bash
# clone and open in intelliJ or any ide, then run Main.java
# or from terminal:
mvn compile exec:java -Dexec.mainClass="com.example.Main"
```
then open: `http://localhost:8080/aggregate`

## Tests

```bash
mvn test
```
## Features
- calls two external apis in parallel
- uses asynchronous programming with vert.x
- combines API responses into a single JSON response
- manages API failures properly
- added circuit breaker support for safer API calls
- includes basic unit testing using JUnit5