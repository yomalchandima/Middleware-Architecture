# SwiftLogistics Middleware - Execution Runbook

## 0. Prerequisites
- **Java 17** and **Maven** installed and on your PATH.
- **Node.js** (v18+) 
- **Docker** and **Docker Compose** installed and running (for Postgres and RabbitMQ).

## 1. Start External Dependencies (Docker)

Navigate to `middleware-esb/` and run
docker-compose up -d

## 2. Start Service Discovery (Eureka)
Navigate to `discovery-server/` and run:
mvn spring-boot:run

## 3. Start Mock Legacy Systems

**A. Mock CMS (SOAP/XML)**
Navigate to `mock-cms/` and run `mvn spring-boot:run`.

**B. Mock ROS (REST/JSON)**
Navigate to `mock-ros/` and run `mvn spring-boot:run`.

**C. Mock WMS (TCP Sockets)**
Navigate to `mock-wms/` and run:
`mvn clean package` then `java -jar target/mock-wms-1.0.0.jar` (or compile and run `WmsServer.java`).

## 4. Start Middleware ESB Core
Navigate to `middleware-esb/` and run:
mvn spring-boot:run

## 5. Start API Gateway
Navigate to `api-gateway/` and run:
mvn spring-boot:run

## 6. Start Client Portal (Frontend)
Navigate to `client-portal/` and run:
npm install   
npm run dev   

## 7. How To Test

### Test 1: Happy Path (End-to-End Success)
1. Ensure all systems above are running.
2. Go to `http://localhost:3000`.
3. Submit an order (e.g., Order ID: `ORD-1001`, Client: `TestUser`).
