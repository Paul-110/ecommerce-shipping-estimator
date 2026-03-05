# E-Commerce Shipping Charge Estimator (Logistics Module)

## 📦 Project Overview
This is a **High-Impact Backend Project** built with **Spring Boot 3** and **Java 17**. It provides a robust, scalable, and precision-oriented logistics engine for a B2B marketplace. The system calculates shipping charges based on actual weight, volumetric weight, distance, and transport modes, ensuring high efficiency for Kirana stores across India.

---

## 🏛️ Architecture
This project follows a **Domain-Driven Layered Architecture**, ensuring high modularity and clear separation of concerns.

![Architecture Diagram](E-Commerce%20Shipping%20Estimator.png)

### 🧩 System Design
The system is built around the **Strategy and Factory patterns** to handle complex logistics rules dynamically.

```mermaid
graph TD
    Client[Client / Swagger UI] --> Controller[Controller Layer]
    Controller --> Service[Service Layer]
    Service --> Factory[TransportStrategyFactory]
    Factory --> Strategy{TransportStrategy}
    Strategy --> Land[LandStrategy]
    Strategy --> Air[AeroplaneStrategy]
    Strategy --> Sea[MiniVanStrategy]
    Service --> Repository[Repository Layer]
    Repository --> DB[(H2 Database)]
```

### 📂 Domain-Based Structure
Instead of a flat structure, the code is organized into **Bounded Contexts**:
- **`shipping`**: Core pricing engine and multi-mode logistics logic.
- **`distance`**: Strategic distance calculations (Haversine/Google).
- **`order`**: Domain models for Orders and Order Items.
- **`analytics`**: Business intelligence and historical shipping data.
- **`system`**: Platform health, metrics, and interceptors.
- **`common`**: Shared entities, exceptions, and global configurations.

---

## 🛠️ Tech Stack
- **Framework**: Spring Boot 3.4.3
- **Language**: Java 17
- **Database**: H2 (In-memory for development/testing)
- **Precision**: `BigDecimal` for all monetary calculations
- **Documentation**: Springdoc OpenAPI / Swagger UI
- **Testing**: JUnit 5, Mockito
- **Build Tool**: Maven
- **Lombok**: Reduced boilerplate code

---

## 🚀 How to Run
1. **Prerequisites**: Ensure you have JDK 17+ and Maven installed.
2. **Clone & Extract**: Navigate to the project root directory.
3. **Run Package**:
   ```bash
   mvn clean package -DskipTests
   ```
4. **Run Application**:
   ```bash
   mvn spring-boot:run
   ```
5. **Access API Documentation**:
   Once the server starts, open your browser and go to:
   [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

---

## 🎯 API Testing in Swagger
Every API call implemented follows a strict domain-driven structure. You can test the following categories in Swagger UI:

| Category | Endpoint | Description |
| :--- | :--- | :--- |
| **Shipping Charge** | `POST /api/v1/shipping-charge/calculate` | Core shipping charge calculation for a request. |
| **Estimation** | `POST /api/v1/shipping/estimate` | Pre-order functional estimation (non-persisted). |
| **Analytics** | `GET /api/v1/shipping/seller/{id}/analytics` | Historical shipping volume and cost insights for sellers. |
| **Pricing Audit** | `GET /api/v1/shipping/{id}/audit` | "Explainable pricing" - returns exact cost breakdown/rules. |
| **Modes Comparison** | `GET /api/v1/shipping/{id}/compare-modes` | Compare Air vs Sea vs Land costs for an order. |
| **Distance** | `GET /api/v1/distance/compare` | Compare Haversine vs Google Distance Matrix formulas. |
| **System** | `GET /api/v1/shipping/system/status` | Real-time system health and processing metrics. |

---

## � Detailed API Reference

### 1. Core Shipping Calculation (`POST /calculate`)
- **Purpose**: Determines the final price for a confirmed order.
- **Logic**: It identifies the nearest warehouse to the seller, fetches all product dimensions, calculates the **Billable Weight** (Max of Actual vs Volumetric), and applies the selected `TransportStrategy`.
- **Persistence**: Saves the calculation result as a `ShippingCharge` entity for historical tracking.

### 2. Pre-Order Estimation (`POST /estimate`)
- **Purpose**: High-speed, stateless estimation for frontend checkout pages.
- **Logic**: Uses the same engine as the core calculation but **skips database persistence**. This is ideal for "instant quote" features where users are just browsing.

### 3. Pricing Audit / Explainability (`GET /{orderId}/audit`)
- **Purpose**: Provides transparency for customer support and business audits.
- **Logic**: Returns a detailed breakdown of *why* a price was reached, highlighting flags like `FREE_SHIPPING_THRESHOLD_MET` or `VOLUMETRIC_WEIGHT_OVERRIDE`.

### 4. Mode Comparison (`GET /{orderId}/compare-modes`)
- **Purpose**: Offers customers choice between Speed and Cost.
- **Logic**: Executes the pricing engine against all available `TransportStrategies` (Air, Land, Sea) simultaneously and returns a comparative list.

### 5. Seller Analytics (`GET /seller/{sellerId}/analytics`)
- **Purpose**: Dashboard integration for sellers to track logistics spend.
- **Logic**: Aggregates historical data to show total shipping volume, average cost per order, and total weight shipped over time.

### 6. Distance Strategy Comparison (`GET /distance/compare`)
- **Purpose**: Engineering/Testing transparency.
- **Logic**: Compares the mathematical **Haversine** distance (great-circle) with **Strategic Mocks** (like Google Distance Matrix) to ensure the engine remains accurate regardless of the provider.

---

## �📐 Design Patterns Followed
- **Strategy Pattern**: Implemented for `TransportMode` (Air, Sea, Land) and `DistanceCalculation` (Haversine vs. Google). This allows swapping algorithms without changing core logic.
- **Factory Pattern**: Used in `TransportStrategyFactory` to dynamically select the correct pricing strategy at runtime based on speed requirements.
- **Layered Architecture**: Strict separation between Controllers (Validation), Services (Business Logic), and Repositories (Persistence).
- **Domain-Driven Design (DDD)**: Logic is partitioned into bounded contexts (`shipping`, `distance`, `analytics`, `order`, `system`) to prevent feature sprawl.
- **Explainability Pattern**: The `PricingAuditService` provides internal visibility into automated pricing decisions.

---

## 🧠 Problems Encountered & Solutions
1. **Precision issues with `double`**:
   - *Problem*: Floating-point arithmetic led to rounding errors in high-volume monetary calculations.
   - *Solution*: Refactored the entire codebase to use `BigDecimal` with `RoundingMode.HALF_UP` and a scale of 2.
2. **Complex Weight Rules**:
   - *Problem*: Measuring only actual weight ignored the space occupied by lightweight bulky items.
   - *Solution*: Implemented **Volumetric Weight** logic `(L×W×H / 5000)` and ensured the engine always selects `max(Actual, Volumetric)`.
3. **Package Feature Sprawl**:
   - *Problem*: The initial structure was becoming hard to maintain with too many services in one package.
   - *Solution*: Restructured into **Domain-Based Grouping**, making the project ready for microservices extraction in the future.

---

## ✨ Why This Project Stands Out?
- **Explainable Pricing**: Unlike simple calculators, this system can "audit" itself, showing exactly which rules were applied to reach a price.
- **Multi-Strategy Engine**: It doesn't just calculate one price; it allows business users to compare different transport modes and distance algorithms in real-time.
- **Clean Code & Validation**: Uses Jakarta Validation for fail-fast input checking and custom exceptions for clear error reporting.
- **Full OpenAPI Metadata**: Every endpoint is rich with metadata, making it developer-friendly and ready for integration-testing.
- **Unit Test Coverage**: Critical services are backed by JUnit tests to ensure logistics logic remains bug-free.

### 🚀 Production Readiness Checklist
1. **Security**: Add Spring Security + JWT.
2. **Database**: Migrate to PostgreSQL/MySQL.
3. **Monitoring**: Prometheus + Grafana.
4. **Integrations**: Live Google Maps API.
5. **DevOps**: Docker + CI/CD.


For Queries: spurgeonpaul11@gmail.com