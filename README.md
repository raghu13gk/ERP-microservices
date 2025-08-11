Microservices ERP (Java Spring Boot) - 3 services
================================================
Services:
  - auth-service (8081)
  - product-service (8082)
  - order-service (8083)

Quick start:
  - Build each service (from each service folder): mvn package
  - Run via Maven: mvn spring-boot:run
  - Or build images and run docker-compose up --build from project root.

Login:
  POST http://localhost:8081/auth/login
  Body: { "username":"admin", "password":"admin" } -> returns { "token":"demo-token-123" }

Example: create order
  curl -X POST http://localhost:8083/api/orders \
   -H "Content-Type: application/json" \
   -H "X-AUTH-TOKEN: demo-token-123" \
   -d '{ "customerName":"Acme", "items":[ {"productId":1,"qty":2} ] }'
