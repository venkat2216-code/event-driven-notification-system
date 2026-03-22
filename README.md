# event-driven-notification-system

Kafka-based event-driven notification system built with Java 17, Maven, Spring Boot, and API Gateway.

## Overview

This project demonstrates asynchronous microservices communication using Kafka.

Flow:
1. Client publishes an event
2. `event-producer-service` sends it to Kafka
3. `notification-service` consumes the event
4. A notification is generated and stored
5. Processing status and notification history can be queried through APIs

## Services

- **api-gateway** — routes requests to backend services
- **event-producer-service** — publishes business events to Kafka
- **notification-service** — consumes events, builds notifications, retries failed sends, and stores notification history

## Tech Stack

- Java 17
- Maven
- Spring Boot 3
- Spring Cloud Gateway
- Apache Kafka
- Docker Compose
- Swagger / OpenAPI

## Core Features

- Publish events to Kafka
- Consume events asynchronously
- Generate notifications by event type
- Fetch notifications by id, user, or event
- Track event processing status

## Advanced Features

- Retry failed notifications up to 3 times
- Failed notifications endpoint
- User notification preferences
- Template-based message generation

## Kafka Topic

- `notification-events`

## Main APIs

### Publish event
```http
POST /events
```

### Get notifications
```http
GET /notifications
GET /notifications/{notificationId}
GET /notifications/user/{userId}
GET /notifications/event/{eventId}
GET /notifications/failed
```

### Preferences and status
```http
GET /preferences/{userId}
POST /preferences
PUT /preferences/{userId}
GET /processing-status/{eventId}
```

## Run

### Start Kafka
```bash
docker compose up -d
```

### Build
```bash
mvn clean install
```

### Run services
```bash
mvn -pl event-producer-service spring-boot:run
mvn -pl notification-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

## Sample Flow

### Publish event
```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "EVT-1001",
    "eventType": "PAYMENT_CAPTURED",
    "userId": "USR-1001",
    "recipient": "user@example.com",
    "channel": "EMAIL",
    "payload": {
      "orderId": "ORD-1001",
      "amount": 125.50,
      "currency": "USD"
    }
  }'
```

### Fetch notifications
```bash
curl http://localhost:8080/notifications
```

### Fetch processing status
```bash
curl http://localhost:8080/processing-status/EVT-1001
```

### Screenshots

### Event Publish Success
Publishes a business event through API Gateway, which is then sent to Kafka by the producer service.

![Event Publish Success](docs/event-publish-success.png)

### Notifications Fetched
Shows the notification created after the Kafka consumer processes the published event asynchronously.

![Notifications Fetched](docs/notifications-fetched.png)

### Processing Status
Displays the final processing state of the event after notification handling is completed.

![Processing Status](docs/processing-status-success.png)

### Kafka and Zookeeper Running
Confirms the local Kafka infrastructure is running through Docker Compose for end-to-end event processing.

![Kafka Docker Containers](docs/kafka-docker-containers.png)
## Why This Project

This repo is meant to demonstrate:
- Kafka producer/consumer flow
- event-driven architecture
- asynchronous notification processing
- retry and status tracking in backend systems
