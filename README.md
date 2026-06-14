# Hexagonal Architecture Demo - Task Management System

A Spring Boot application demonstrating **Hexagonal Architecture** (also known as **Ports and Adapters**) with a Task Management system. This project showcases clean separation of concerns, dependency inversion, and testable code structure.

## 📋 Table of Contents

- [Architecture Overview](#architecture-overview)
- [What is Hexagonal Architecture?](#what-is-hexagonal-architecture)
- [Project Structure](#project-structure)
- [Key Design Principles](#key-design-principles)
- [Technologies Used](#technologies-used)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Benefits of This Architecture](#benefits-of-this-architecture)

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                     Infrastructure Layer                      │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              Inbound Adapters (Input)                │   │
│  │         REST API Controllers & DTOs                   │   │
│  └──────────────────┬───────────────────────────────────┘   │
│                     │                                         │
│  ┌─────────────────▼────────────────────────────────────┐   │
│  │              Application Layer                        │   │
│  │        Use Cases & Business Orchestration             │   │
│  └─────────────────┬────────────────────────────────────┘   │
│                     │                                         │
│  ┌─────────────────▼────────────────────────────────────┐   │
│  │                Domain Layer (Core)                    │   │
│  │        Business Logic & Domain Models                 │   │
│  │              No External Dependencies                 │   │
│  └─────────────────┬────────────────────────────────────┘   │
│                     │                                         │
│  ┌─────────────────▼────────────────────────────────────┐   │
│  │             Outbound Adapters (Output)                │   │
│  │      PostgreSQL Repository & Persistence              │   │
│  └───────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### Layer Interaction Flow

**REST Request → Controller → Application Service → Domain Logic → Repository → Database**

The dependency rule: **Dependencies point inward** (Infrastructure → Application → Domain)

## 🎯 What is Hexagonal Architecture?

Hexagonal Architecture (coined by Alistair Cockburn) is a software design pattern that creates loosely coupled application components.

### Core Concepts

1. **Domain (Core/Hexagon)**: The business logic lives here, completely isolated from external concerns
   - Pure business rules
   - Domain models
   - Domain exceptions
   - No framework dependencies

2. **Ports**: Interfaces that define contracts
   - **Input Ports**: Define use cases (e.g., `TaskService`)
   - **Output Ports**: Define what the domain needs from external systems (e.g., `TaskRepository`)

3. **Adapters**: Implementations that connect to the outside world
   - **Inbound/Primary Adapters**: Drive the application (e.g., REST controllers, CLI)
   - **Outbound/Secondary Adapters**: Driven by the application (e.g., database repositories, external APIs)

### Why "Hexagonal"?

The hexagon shape symbolizes that the architecture can have **multiple adapters** on each side - it's not limited to just one input or output method.

## 📁 Project Structure

```
dev.hazegh.demo_hexagonal_architecture/
│
├── domain/                                    # 🔵 CORE DOMAIN (No external dependencies)
│   ├── model/
│   │   ├── Task.java                         # Domain entity with business logic
│   │   └── TaskStatus.java                   # Enum (TODO, IN_PROGRESS, DONE)
│   ├── exception/
│   │   ├── TaskNotFoundException.java
│   │   └── InvalidTaskStateException.java
│   └── port/
│       └── output/
│           └── TaskRepository.java           # Output port interface
│
├── application/                               # 🟢 APPLICATION LAYER
│   ├── port/
│   │   └── input/
│   │       └── TaskService.java              # Input port (use case interface)
│   └── service/
│       └── TaskServiceImpl.java              # Use case implementation
│
└── infrastructure/                            # 🟠 INFRASTRUCTURE LAYER
    └── adapter/
        ├── input/
        │   └── rest/
        │       ├── TaskController.java       # REST API adapter
        │       ├── dto/
        │       │   ├── CreateTaskRequest.java
        │       │   ├── UpdateTaskRequest.java
        │       │   ├── ChangeStatusRequest.java
        │       │   └── TaskResponse.java
        │       └── exception/
        │           ├── GlobalExceptionHandler.java
        │           └── ErrorResponse.java
        └── output/
            └── persistence/
                ├── entity/
                │   └── TaskJpaEntity.java    # JPA entity (infrastructure concern)
                ├── mapper/
                │   └── TaskMapper.java       # Maps between domain and JPA
                ├── TaskJpaRepository.java    # Spring Data JPA interface
                └── TaskRepositoryAdapter.java # Implements domain port
```

## 🔑 Key Design Principles

### 1. Dependency Inversion Principle
- High-level modules (domain) don't depend on low-level modules (infrastructure)
- Both depend on abstractions (ports/interfaces)

### 2. Separation of Concerns
- **Domain**: Business rules (e.g., "A completed task cannot go back to TODO")
- **Application**: Orchestration (e.g., "Find task, change status, save task")
- **Infrastructure**: Technical details (e.g., REST, JPA, PostgreSQL)

### 3. Testability
- Domain logic can be tested without any frameworks
- Application logic can be tested with mocked repositories
- Each layer can be tested independently

### 4. Flexibility
- Easy to swap adapters (e.g., PostgreSQL → MongoDB, REST → GraphQL)
- Domain remains unchanged when infrastructure changes

## 🛠️ Technologies Used

- **Java 21**
- **Spring Boot 4.0.1**
  - Spring Web (REST API)
  - Spring Data JPA (Persistence)
  - Spring Validation (Bean validation)
- **PostgreSQL** (Production database)
- **H2** (Test database)
- **Lombok** (Reduce boilerplate)
- **Maven** (Build tool)
- **Docker & Docker Compose** (Containerization)
- **JUnit 5 & Mockito** (Testing)

## 🚀 Getting Started

### Prerequisites

- Java 21 or higher
- Docker and Docker Compose
- Maven 3.9+ (or use the included Maven wrapper)

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/demo-hexagonal-architecture.git
cd demo-hexagonal-architecture
```

### 2. Start PostgreSQL Database

```bash
docker-compose up -d
```

This will start PostgreSQL on `localhost:5432` with:
- Database: `taskdb`
- Username: `taskuser`
- Password: `taskpass`

### 3. Run the Application

**Using Maven Wrapper (Recommended):**
```bash
./mvnw spring-boot:run
```

**Or using Maven:**
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Verify the Application

```bash
curl http://localhost:8080/api/tasks
```

You should receive an empty array `[]` (no tasks yet).

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api/tasks
```

### Endpoints

#### 1. Create a Task
```bash
POST /api/tasks
Content-Type: application/json

{
  "title": "Learn Hexagonal Architecture",
  "description": "Study the concepts and implement a demo project"
}

Response: 201 Created
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "Learn Hexagonal Architecture",
  "description": "Study the concepts and implement a demo project",
  "status": "TODO",
  "createdAt": "2025-12-26T10:00:00",
  "updatedAt": "2025-12-26T10:00:00"
}
```

#### 2. Get All Tasks
```bash
GET /api/tasks

Response: 200 OK
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "title": "Learn Hexagonal Architecture",
    "description": "Study the concepts and implement a demo project",
    "status": "TODO",
    "createdAt": "2025-12-26T10:00:00",
    "updatedAt": "2025-12-26T10:00:00"
  }
]
```

#### 3. Get Task by ID
```bash
GET /api/tasks/{id}

Response: 200 OK
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "Learn Hexagonal Architecture",
  "description": "Study the concepts and implement a demo project",
  "status": "TODO",
  "createdAt": "2025-12-26T10:00:00",
  "updatedAt": "2025-12-26T10:00:00"
}
```

#### 4. Update Task
```bash
PUT /api/tasks/{id}
Content-Type: application/json

{
  "title": "Master Hexagonal Architecture",
  "description": "Deep dive into advanced concepts"
}

Response: 200 OK
```

#### 5. Change Task Status
```bash
PATCH /api/tasks/{id}/status
Content-Type: application/json

{
  "status": "IN_PROGRESS"
}

Response: 200 OK
```

Valid status transitions:
- `TODO` → `IN_PROGRESS` ✅
- `TODO` → `DONE` ✅
- `IN_PROGRESS` → `DONE` ✅
- `DONE` → `TODO` ❌ (Business rule violation)
- `DONE` → `IN_PROGRESS` ❌ (Business rule violation)

#### 6. Delete Task
```bash
DELETE /api/tasks/{id}

Response: 204 No Content
```

### Error Responses

#### Validation Error
```json
{
  "timestamp": "2025-12-26T10:00:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input data",
  "path": "/api/tasks",
  "validationErrors": [
    {
      "field": "title",
      "message": "Title is required"
    }
  ]
}
```

#### Not Found
```json
{
  "timestamp": "2025-12-26T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Task not found with id: 550e8400-e29b-41d4-a716-446655440000",
  "path": "/api/tasks/550e8400-e29b-41d4-a716-446655440000"
}
```

#### Invalid State Transition
```json
{
  "timestamp": "2025-12-26T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Failed to change status: Cannot move a completed task back to TODO",
  "path": "/api/tasks/550e8400-e29b-41d4-a716-446655440000/status"
}
```

## 🧪 Testing

### Run All Tests
```bash
./mvnw test
```

### Test Structure

#### Unit Tests
- **Domain Tests** (`TaskTest.java`): Test business logic in isolation
- **Application Tests** (`TaskServiceImplTest.java`): Test use cases with mocked dependencies
- **Mapper Tests** (`TaskMapperTest.java`): Test data transformations

#### Integration Tests
- **REST API Tests** (`TaskControllerIntegrationTest.java`): End-to-end API testing
- **Repository Tests** (`TaskRepositoryAdapterTest.java`): Database integration testing

### Test Coverage
The tests demonstrate:
- ✅ Business rule enforcement (e.g., status transition rules)
- ✅ Validation handling
- ✅ Error scenarios (not found, invalid state)
- ✅ CRUD operations
- ✅ Mapper bidirectional conversions
- ✅ Repository persistence

## 💡 Benefits of This Architecture

### 1. **Independence from Frameworks**
- The core business logic doesn't depend on Spring, JPA, or any framework
- Frameworks become implementation details

### 2. **Testability**
- Domain logic can be tested without any infrastructure
- Easy to write unit tests with minimal setup
- Clear boundaries make mocking straightforward

### 3. **Flexibility**
- **Database change**: Swap PostgreSQL for MongoDB without touching domain/application
- **API change**: Add GraphQL alongside REST without modifying business logic
- **Add new adapters**: CLI, gRPC, message queue - all without changing the core

### 4. **Maintainability**
- Clear separation makes code easier to understand
- Changes in one layer don't ripple through the entire application
- Each component has a single responsibility

### 5. **Business Logic Protection**
- Domain rules are explicit and enforced in one place
- No risk of bypassing business logic through different entry points

### 6. **Team Scalability**
- Different teams can work on different layers independently
- Clear contracts (ports) reduce integration conflicts

## 🔄 Example: Swapping Adapters

### Current Setup
- REST API (Inbound)
- PostgreSQL (Outbound)

### Adding a New Adapter (e.g., CLI)
You can add a CLI adapter without changing domain or application:

```java
@Component
public class TaskCliAdapter implements CommandLineRunner {
    private final TaskService taskServicePort;
    
    @Override
    public void run(String... args) {
        Task task = taskServicePort.createTask("CLI Task", "Created from CLI");
        System.out.println("Created task: " + task.getId());
    }
}
```

### Swapping Database (PostgreSQL → MongoDB)
Just create a new adapter implementing `TaskRepository`:

```java
@Repository
public class MongoTaskRepository implements TaskRepository {
    private final MongoTemplate mongoTemplate;
    // Implementation using MongoDB
}
```

**The domain and application layers remain unchanged!**

## 🐳 Docker Commands

```bash
# Start PostgreSQL
docker-compose up -d

# Stop PostgreSQL
docker-compose down

# View logs
docker-compose logs -f postgres

# Clean up (removes volumes)
docker-compose down -v
```

## 📝 Environment Variables

Copy `.env.example` to `.env` and customize if needed:

```bash
cp .env.example .env
```

Default values:
- `POSTGRES_DB=taskdb`
- `POSTGRES_USER=taskuser`
- `POSTGRES_PASSWORD=taskpass`
- `POSTGRES_PORT=5432`

## 🤝 Contributing

Contributions are welcome! This is a demo project for learning purposes.

## 📖 Further Reading

- [Hexagonal Architecture by Alistair Cockburn](https://alistair.cockburn.us/hexagonal-architecture/)
- [Clean Architecture by Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Ports and Adapters Pattern](https://herbertograca.com/2017/09/14/ports-adapters-architecture/)

## 📄 License

This project is open source and available under the MIT License.

---

**Built with ❤️ to demonstrate Hexagonal Architecture principles**

