# Testing Playground 🧪

A **Java 21 + Spring Boot 3.5.x** project created to explore and demonstrate **modern testing practices**.  
This is not a production system — it’s a hands-on **playground** for learning, experimenting, and documenting testing techniques.

---

## 🎯 Purpose

The main goal is to **push beyond basic tests** and cover:

- **Unit Testing**
    - Isolated business logic with mocks and stubs (Mockito, AssertJ).
    - Examples of state vs interaction verification.

- **Integration Testing**
    - Testing Spring components with real wiring and in-memory DB (H2/Testcontainers).
    - MockMvc for controller-layer testing.

- **Advanced Testing Features**
    - ArgumentCaptor
    - `doAnswer()` for simulating side effects
    - Parameterized and Dynamic tests
    - Exception assertions
    - Concurrency testing
    - Time control with `Clock`

- **Resilience Testing**
    - Retry, Circuit Breaker, Timeouts, and Chaos experiments.

---

## 🚀 Getting Started

### Prerequisites
- Java 21
- Maven 3.8+
- An IDE with Lombok and annotation processing enabled (IntelliJ recommended)

### Build & Run Tests
```bash
# Clean and run all tests
mvn clean test