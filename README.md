# quarkus-tuto

This repository providing an example of how to use Quarkus framework.
They do not cover all use cases, but offer an easy way to get started with this tool.

## Requirements
- Java 21
- Maven

## Getting Started

Start the app via the command line:
```bash
mvn quarkus:dev
```
The app will be available through the url http://localhost:8080
Quarkus provides a tool UI available through the url http://localhost:8080/q/dev-ui/welcome 

## Projects and URLs

| Service    | URL                               | Use case                     |
|------------|-----------------------------------|------------------------------|
| Product    | http://localhost:8080/api/product | Standard CRUD sample         |
| Prometheus | http://localhost:8080/q/metrics   | Standard prometheus metrics  |
| Smallrye   |http://localhost:8080/q/health| Liveness and readiness probe |


