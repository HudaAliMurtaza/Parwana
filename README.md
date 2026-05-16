# Parwana — Sovereign Response System

**Parwana** (Disaster & Refugee Relief Management System) is a high-performance JavaFX application designed for real-time coordination of relief efforts, refugee registration, and resource logistics. It provides a centralized "Command Center" for mission-critical disaster response.

---

## Screenshots

### Login
![Login](screenshots/login.png)

### Command Center Dashboard
![Dashboard](screenshots/dashboard.png)

### Refugee Registration
![Refugee Registration](screenshots/refugee%20registration.png)

### Camp Allocation
![Camp Allocation](screenshots/camp%20allocation.png)

### NGO Tasking
![NGO Tasking](screenshots/ngo%20tasking.png)

### Resource Ledger
![Resource Ledger](screenshots/resource%20ledger.png)

### PDF Export
![Export PDF](screenshots/export%20pdf.png)

### Audit Report Example
![Audit Report](screenshots/audit%20report%20example.png)

### Database Schema
![Database Tables](screenshots/db%20tables%20mysql.png)

### Package Layout
![Project Package Layout](screenshots/project%20package%20layout.png)

---

## Key Features

- **Command Center HUD** — Interactive geospatial mapping (Leaflet.js) and real-time operational metrics with live refresh via the Observer pattern.
- **Refugee Registry** — Comprehensive biometric and demographic registration with status verification workflows.
- **Camp Allocation** — Automated logic for assigning refugees based on camp capacity and occupancy tracking.
- **NGO Tasking** — Kanban-style task management for coordinating NGO operations in designated Red-Zone areas.
- **Resource & Fund Ledger** — Transparent tracking of resource deliveries, distributions, and financial allocations.
- **Audit Reporting** — Pluggable report generation via the Strategy pattern (Financial, Resource, Refugee reports) using Apache PDFBox.

---

## Architecture & Design Patterns

Parwana follows a layered architecture with strict separation of concerns, applying both GRASP principles and GoF design patterns:

### GRASP Principles

| Principle | Implementation |
|---|---|
| **Information Expert** | Model classes own their domain logic — `Camp.hasAvailableSlot()`, `FundSource.hasSufficientBalance()`, `Resource.hasStock()`, `Refugee.isEligibleForAllocation()` |
| **Low Coupling** | Controllers never instantiate DAOs or services directly — all dependencies come from `DAOFactory` and `ServiceFactory` |
| **High Cohesion** | Controllers handle only UI events; all business logic lives in dedicated service classes (`RefugeeService`, `CampService`, `NgoService`, `ResourceService`, `FundService`, `RedZoneService`) |
| **Protected Variation** | `BaseDAO<T>` generic interface + domain-specific DAO interfaces shield controllers from concrete database implementations |
| **Controller** | JavaFX controllers delegate to service layer and only manage UI state |
| **Polymorphism** | `Transaction.getTransactionType()` allows uniform handling of `DeliveryTransaction` and `DistributionTransaction` |

### GoF Design Patterns

| Pattern | Implementation |
|---|---|
| **Singleton** | `DatabaseConnection` (shared JDBC connection), `SessionManager` (authenticated user session) |
| **Factory Method** | `DAOFactory` (creates DAO interface instances), `ServiceFactory` (creates service instances) |
| **Strategy** | `ReportStrategy` interface with `FinancialReportStrategy`, `ResourceReportStrategy`, `RefugeeReportStrategy` — `ReportContext` delegates to the chosen strategy |
| **Observer** | `AppEventBus` with `subscribe/publish` — services publish `stats_changed` events, `CommandCenterController` subscribes for live dashboard refresh |

### OOP Principles

| Principle | Implementation |
|---|---|
| **Inheritance** | `Transaction` abstract superclass → `DeliveryTransaction`, `DistributionTransaction` |
| **Custom Exception** | `DatabaseException` (unchecked) replaces all swallowed `SQLExceptions` for proper error propagation |

---

## Technology Stack

- **Language**: Java 9+
- **UI Framework**: JavaFX 21 (with FXML and custom CSS Design System)
- **Database**: MySQL (Persistence Layer via DAO Pattern)
- **Build System**: Maven
- **Key Libraries**:
    - Apache PDFBox (Reporting)
    - MySQL Connector/J (Persistence)
    - JavaFX Web (Interactive Mapping via Leaflet.js)

---

## Project Structure

```
src/main/java/com/parwana/
├── controller/        # JavaFX UI controllers (GRASP Controller)
├── db/
│   ├── dao/           # DAO interfaces (GRASP Protected Variation)
│   └── factory/       # DAOFactory (GoF Factory Method)
├── exception/         # DatabaseException (custom unchecked exception)
├── model/             # Domain entities with expert methods (GRASP Information Expert)
├── report/            # ReportStrategy + concrete strategies (GoF Strategy)
├── service/           # Business logic services + ServiceFactory (GRASP High Cohesion)
├── reliefsystem/      # Application entry point
└── util/              # AppEventBus (GoF Observer), SessionManager (GoF Singleton), helpers

src/main/resources/
├── com/parwana/       # FXML views, CSS design system, web assets (map.html)
docs/                  # Sequence diagrams, domain model, use case specs
screenshots/           # Application screenshots
```

---

## Setup & Execution

### Prerequisites
- JDK 21 or higher
- MySQL Server (with a database named `parwana_db` or configured in `DatabaseConnection.java`)
- Maven

### Running the Application
1. Initialize the database schema (handled automatically on first run by `DatabaseInitializer`).
2. Execute via Maven:
    ```bash
    mvn clean javafx:run
    ```

---

## Default Credentials
The system comes pre-seeded with the following administrative account:
- **Username**: `admin`
- **Password**: `admin`

---

## Documentation
Extended documentation, including Sequence Diagrams, Domain Models, and Use Case specifications, can be found in the `docs/` directory.
