# VoltCharge India — EV Charging Station Management System

A complete **Full-Stack Java Spring Boot 3** web application built as a B.Tech college project, ready to open, run, and demonstrate directly in **Visual Studio Code**.

> **Important Note:** Both the **EV Charging Simulation** (powered by Java `ScheduledExecutorService`) and the **Payment System** (UPI / Card / Cash) are software simulations created for educational demonstration. The app does **not** control real EV hardware or process real banking transactions.

---

## 1. Tech Stack

- **Backend:** Java 25+, Spring Boot 3.4.5, Spring MVC, Spring Data JPA, Hibernate ORM, Spring Security 6 (BCrypt + RBAC + CSRF), Jakarta Validation, Maven
- **Frontend:** HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons, Thymeleaf Templates, Zero-Dependency Canvas Charts
- **Database:** MySQL 8 (`ev_charging_db`) with JDBC connectivity (plus optional H2 in-memory profile for automated testing / quick offline demo)
- **Tools:** Visual Studio Code, Java Extension Pack, Spring Boot Extension Pack, MySQL Workbench

---

## 2. Sample Login Credentials

| Role | Login URL | Email | Password |
|---|---|---|---|
| **Administrator** | `/admin/login` | `admin@evcharge.in` | `Admin@123` |
| **Customer 1** | `/login` | `rahul@evcharge.in` | `Customer@123` |
| **Customer 2** | `/login` | `priya@evcharge.in` | `Customer@123` |
| **Customer 3** | `/login` | `arjun@evcharge.in` | `Customer@123` |

*(You can also register a brand-new customer account at `/register`.)*

---

## 3. Project Architecture Diagram

```mermaid
flowchart TB
    Browser["Browser (HTML5 / CSS3 / Bootstrap 5 / JS)"] --> Security["Spring Security 6 (BCrypt, RBAC, CSRF)"]
    Security --> Controllers["MVC & REST Controllers"]
    Controllers --> Services["Service Layer (Interfaces + Impls)"]
    Services --> Simulator["Java ScheduledExecutorService (Charging Simulator)"]
    Services --> Repos["Spring Data JPA Repositories"]
    Repos --> Hibernate["Hibernate ORM / JDBC (HikariCP)"]
    Hibernate --> MySQL[("MySQL 8: ev_charging_db")]
    Controllers --> Thymeleaf["Thymeleaf Templates"]
    Thymeleaf --> Browser
```

---

## 4. Database ER Diagram (`ev_charging_db`)

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : places
    USERS ||--o{ CHARGING_SESSIONS : runs
    USERS ||--o{ PAYMENTS : pays
    CHARGING_STATIONS ||--o{ CHARGERS : contains
    CHARGING_STATIONS ||--o{ BOOKINGS : hosts
    CHARGERS ||--o{ BOOKINGS : reserved_for
    BOOKINGS ||--o| CHARGING_SESSIONS : starts
    CHARGING_SESSIONS ||--o| PAYMENTS : generates

    USERS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar phone
        varchar password
        varchar role
        bit enabled
        datetime created_at
    }
    CHARGING_STATIONS {
        bigint id PK
        varchar station_code UK
        varchar name
        varchar address
        varchar city
        varchar state
        varchar charger_type
        decimal charging_capacity_kw
        decimal price_per_kwh
        int total_chargers
        varchar status
    }
    CHARGERS {
        bigint id PK
        bigint station_id FK
        varchar charger_code UK
        varchar charger_name
        varchar charger_type
        varchar connector_type
        decimal power_capacity_kw
        decimal price_per_kwh
        varchar status
    }
    BOOKINGS {
        bigint id PK
        varchar booking_code UK
        bigint user_id FK
        bigint station_id FK
        bigint charger_id FK
        date booking_date
        varchar time_slot
        varchar status
    }
    CHARGING_SESSIONS {
        bigint id PK
        varchar session_code UK
        bigint booking_id FK
        bigint user_id FK
        bigint station_id FK
        bigint charger_id FK
        datetime start_time
        datetime end_time
        decimal current_soc_percent
        bigint simulated_duration_seconds
        decimal energy_consumed_kwh
        decimal total_cost
        varchar status
    }
    PAYMENTS {
        bigint id PK
        varchar invoice_code UK
        varchar receipt_code UK
        bigint session_id FK
        bigint user_id FK
        bigint booking_id FK
        decimal energy_consumed_kwh
        decimal price_per_kwh
        decimal total_amount
        varchar payment_method
        varchar payment_status
        varchar transaction_ref
    }
```

---

## 5. Key Features

- **Role-Based Auth & Separate Admin Login:** BCrypt password encryption, duplicate email prevention, input validation, separate `/login` and `/admin/login` portals.
- **10 Sample Indian Charging Stations:** Across Bengaluru, Mumbai, New Delhi, Hyderabad, Chennai, Pune, Kolkata, Ahmedabad, Jaipur, and Kochi with 32 AC & DC Fast chargers.
- **Search & Filters:** Filter stations by name/area keyword, city, and charger type (`AC` / `DC_FAST`).
- **Conflict-Free Booking System:** Choose station → charger → date → 1-hour slot. Prevents double booking dynamically in both UI and Java service transactions.
- **Real-Time Java Charging Simulation:** Powered by `ScheduledExecutorService` with exact calculation:
  - `Energy (kWh) = Charger Power (kW) × (Simulated Seconds / 3600)`
  - `Cost (₹) = Energy (kWh) × Price per kWh`
  - Example: `7 kW × 1 hour = 7 kWh`; at `₹12/kWh` → `₹84.00`.
  - Default demo speed multiplier: `60x` (`1 real second = 1 simulated minute`). Configurable via `app.charging.simulation-speed-multiplier` in `application.properties`.
- **Automatic Printable Invoice & Demo Payments:** Auto-generated upon stop/completion, printable via `@media print`, simulated UPI / Card / Cash confirmation with payment receipt.
- **Admin Dashboard:** KPI cards, revenue-by-city bar chart, charger status donut chart, full CRUD for stations & chargers (with safe delete), customer list, booking status control, live session monitoring & force-stop, payment records.

---

## 6. REST API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/stations?keyword=&city=&chargerType=` | Public | Search & filter charging stations |
| `GET` | `/api/stations/{stationId}/chargers` | Public | List chargers for a station |
| `GET` | `/api/bookings/slots?chargerId=&date=` | Customer / Admin | Check booked vs available time slots |
| `GET` | `/api/charging/status/{sessionId}` | Customer / Admin | Live charging simulation metrics JSON |
| `POST` | `/api/charging/stop/{sessionId}` | Customer / Admin | Stop charging & auto-generate bill |
| `GET` | `/api/payments/my` | Customer / Admin | Fetch logged-in user's payment records |

---

## 7. Step-by-Step Setup in Visual Studio Code

### Prerequisites
1. **Java JDK 25** (installed on your system)
2. **Apache Maven** (or run from VS Code Maven panel)
3. **MySQL Server 8** & **MySQL Workbench**
4. **Visual Studio Code** with extensions:
   - Extension Pack for Java (`vscjava.vscode-java-pack`)
   - Spring Boot Extension Pack (`vmware.vscode-boot-dev-pack`)

### Step 1: Set Up MySQL Database
1. Open **MySQL Workbench** and connect to your local MySQL 8 server (`localhost:3306`).
2. Open and execute `database/ev_charging_db.sql`.
3. Verify `ev_charging_db` appears with all 6 tables (`users`, `charging_stations`, `chargers`, `bookings`, `charging_sessions`, `payments`).

### Step 2: Configure Database Credentials
Set the MySQL credentials in your terminal before running the application. The username defaults to `root`; set `DB_PASSWORD` to your local MySQL password. Keep credentials out of source control.

PowerShell:
```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```

macOS / Linux:
```bash
export DB_USERNAME=root
export DB_PASSWORD=YOUR_MYSQL_PASSWORD
```

### Step 3: Open & Run in VS Code
1. Open the folder `ev-charging-system` in **Visual Studio Code**.
2. Wait for Maven/Java to import `pom.xml`.
3. Open `src/main/java/com/evcharging/EvChargingApplication.java` and click **Run** (or press **F5** and select **Run EV Charging System (MySQL)**).
4. Or run from terminal:
   ```bash
   mvn spring-boot:run
   ```
5. Open your browser at:
   **http://localhost:8080**

### Optional: Run Without MySQL (H2 Demo Mode)
If you want to preview immediately without starting MySQL:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
*(All sample users, 10 Indian stations, 32 chargers, bookings, and invoices are auto-seeded!)*

### Run Automated Tests
```bash
mvn test
```

---

## 8. Folder Structure

```text
ev-charging-system/
├── src/main/java/com/evcharging/
│   ├── EvChargingApplication.java
│   ├── config/          (SecurityConfig, DatabaseConfig, DataInitializer, ...)
│   ├── controller/      (Home, User, Station, Booking, Charging, Payment, Admin)
│   ├── dto/             (Form, Dashboard, Simulation & API DTOs)
│   ├── entity/          (BaseEntity, User, ChargingStation, Charger, Booking, ChargingSession, Payment, Enums)
│   ├── exception/       (Custom exceptions + GlobalExceptionHandler)
│   ├── repository/      (6 Spring Data JPA repositories)
│   ├── service/         (Service interfaces + CustomUserDetailsService)
│   │   └── impl/        (Service implementations incl. ScheduledExecutorService simulation)
│   └── util/            (CodeGenerator, TimeSlotUtil, EnergyCalculator)
├── src/main/resources/
│   ├── templates/       (Thymeleaf pages for public, customer & admin portals)
│   ├── static/css/      (style.css)
│   ├── static/js/       (app.js, charging.js, charts.js)
│   ├── application.properties
│   └── application-h2.properties
├── src/test/java/com/evcharging/
│   └── EvChargingApplicationTests.java
├── database/
│   └── ev_charging_db.sql
├── .vscode/
│   ├── extensions.json
│   └── launch.json
├── pom.xml
└── README.md
```
