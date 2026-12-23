# Render Spring AI

A minimal Spring Boot 4 MVC application that renders **hello render!** with Thymeleaf.

## Stack

- Java 21
- Spring Boot 4.0.0
- Gradle (Groovy DSL)
- Spring MVC
- Thymeleaf
- Docker multi-stage build

## Run locally

Requires JDK 21 and Gradle 9.2.1 or compatible.

```bash
gradle bootRun
```

Open http://localhost:8080.

## Build and run with Docker

Build the image from the repository root:

```bash
docker build -t render-spring-ai .
```

Run it locally:

```bash
docker run --rm -p 8080:8080 render-spring-ai
```

The application reads the `PORT` environment variable and defaults to `8080`.

## Deploy to Render

1. Create a **Web Service** and connect this repository.
2. Select **Docker** as the runtime.
3. Set the Dockerfile path to `./Dockerfile`.
4. Deploy. No GitHub Actions workflow is required; Render builds the Dockerfile itself.
