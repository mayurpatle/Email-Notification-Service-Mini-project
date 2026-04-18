# Email Notification Service — Event-Driven with Kafka

A production-grade mini-project demonstrating **asynchronous, decoupled
communication** between two Spring Boot services using **Apache Kafka**.

---

## The Story (How a Registration Becomes an Email)

Imagine you just signed up on a website. Behind the scenes, here's the journey
of your registration request:

### Step 1 — The Front Door (User Service, port 8081)
You send a `POST /api/users/register` with your name and email. The
**UserController** is the receptionist — it validates the form and hands it off
to the **UserService** (the manager).

### Step 2 — Saving to the Ledger (H2 Database)
The manager (UserService) hands the record to the **UserRepository** (the
filing clerk), which saves your details to the H2 in-memory database. You now
officially exist in the system.

### Step 3 — Pinning the Ticket to the Rail (Kafka Producer)
Right after saving, the manager tells the **UserEventPublisher** (the
dispatcher): *"Announce that a new user just registered!"* The dispatcher
wraps your info into a `UserRegisteredEvent` and uses `KafkaTemplate` to drop
the message onto the Kafka topic `user-registered-events`.

**Crucial point:** at this exact moment, your HTTP response (`201 Created`) is
already on its way back to you. The User Service does NOT wait for the email
to be sent. It's done.

### Step 4 — The Kitchen Picks Up the Ticket (Notification Service, port 8082)
Meanwhile, a completely separate application has been sitting there listening.
The **UserRegistrationListener**, marked with `@KafkaListener`, is subscribed
to the `user-registered-events` topic. The moment your event lands on the
topic, Kafka delivers it to this listener.

### Step 5 — Sending the Welcome Email (The Console)
The listener hands the event to the **EmailService**, which composes a
friendly welcome message and "sends" it — in this demo, that means logging a
beautifully formatted email to the console. In production, this would call
SendGrid, AWS SES, or an SMTP server.

---

## Why This Design?

| Tight Coupling (bad) | Event-Driven (this project) |
|---|---|
| User Service calls Email Service directly via REST | User Service publishes an event, doesn't care who listens |
| If Email Service is down, registration fails | If Notification Service is down, messages wait in Kafka |
| Adding SMS means changing User Service code | Adding SMS means writing a new consumer — zero User Service changes |
| User waits for email to send | User gets instant response |

---

## Project Structure

```
email-notification-system/
├── pom.xml                           <-- parent POM
├── docker-compose.yml                <-- local Kafka + Zookeeper
├── user-service/                     <-- PRODUCER (port 8081)
│   ├── pom.xml
│   └── src/main/java/com/example/userservice/
│       ├── UserServiceApplication.java
│       ├── config/KafkaProducerConfig.java
│       ├── controller/UserController.java
│       ├── dto/UserRegistrationRequest.java
│       ├── dto/UserResponse.java
│       ├── entity/User.java
│       ├── event/UserRegisteredEvent.java
│       ├── exception/GlobalExceptionHandler.java
│       ├── kafka/UserEventPublisher.java
│       ├── repository/UserRepository.java
│       └── service/UserService.java
└── notification-service/             <-- CONSUMER (port 8082)
    ├── pom.xml
    └── src/main/java/com/example/notificationservice/
        ├── NotificationServiceApplication.java
        ├── config/KafkaConsumerConfig.java
        ├── event/UserRegisteredEvent.java
        ├── kafka/UserRegistrationListener.java
        └── service/EmailService.java
```

---

## How to Run

### 1. Start Kafka
```bash
docker-compose up -d
```

### 2. Build everything
```bash
mvn clean install
```

### 3. Run both services (in separate terminals)
```bash
# Terminal 1
cd user-service && mvn spring-boot:run

# Terminal 2
cd notification-service && mvn spring-boot:run
```

### 4. Register a user
```bash
curl -X POST http://localhost:8081/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Mayur Patle","email":"mayur@example.com"}'
```

### 5. Watch the magic
- **User Service console** logs: *"Published event to Kafka..."*
- **Notification Service console** logs the full welcome email

---

## Key Spring-Kafka Concepts Demonstrated

1. **`KafkaTemplate<K, V>`** — the producer's "send" helper, type-safe.
2. **`@KafkaListener(topics = "...")`** — declarative consumer, zero boilerplate.
3. **`ProducerFactory` / `ConsumerFactory`** — wire up serializers (JSON).
4. **`JsonSerializer` / `JsonDeserializer`** — convert POJOs ↔ bytes.
5. **Consumer group** (`spring.kafka.consumer.group-id`) — enables scaling:
   launch 3 notification services and Kafka automatically load-balances messages.
6. **Topic auto-creation** — handled by `KafkaAdmin` + `NewTopic` bean.
7. **Trusted packages** — security setting so the consumer will deserialize
   events only from known packages.

---

## SOLID Applied

- **S**ingle Responsibility — each class has one job (Controller routes,
  Service orchestrates, Repository persists, Publisher publishes, Listener listens).
- **O**pen/Closed — want to add an SMS consumer? Create a new class that
  subscribes to the same topic. Nothing existing changes.
- **L**iskov — all Spring-managed beans respect their contracts.
- **I**nterface Segregation — `UserRepository` exposes only JPA methods, not a fat API.
- **D**ependency Inversion — constructor injection everywhere; the Controller
  depends on `UserService` abstraction, not a concrete implementation detail.
