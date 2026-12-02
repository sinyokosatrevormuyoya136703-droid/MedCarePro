# MedCare Pro — Smart Hospital & Clinic Management System

> **Course:** 3EV3 – Advanced Java Technology (AJT) Mini Project (A.Y. 2026-27)  
> **Task:** Task 4 – Final Project Submission and Deployment

---

## 1. Project Title & Description

**MedCare Pro** is an integrated Healthcare & Clinic Management Information System built with **Java 21**, **Java Swing (FlatLaf)**, an embedded **Java HTTP Web Server (`com.sun.net.httpserver.HttpServer`)**, and **JDBC 4.0**. It provides both a rich desktop client and a cloud-deployable live web portal backed by the exact same Data Access Object (DAO) layer and relational SQL database.

The system eliminates paper-based clinical bottlenecks by managing:
- **Role-Based Authentication** (`ADMIN` and `RECEPTIONIST` accounts)
- **Patient Lifecycle Management** (Registration, Search, Update, Deletion, Medical History, CSV Export)
- **Doctors Directory & Scheduling** (Specializations, Consultation Fees, Availability Toggling)
- **Appointments Management** (Slot Booking, Status Filtering, Completion/Cancellation)
- **Automated Billing & Tax Invoices** (Fee Breakdown, Discounts, Payment Modes, Printable Receipts)
- **Executive Analytics Dashboard** (Live KPI Counters & Financial CSV Reports)

---

## 2. Technologies and Tools Used

| Layer | Technology / Tool | Purpose |
|---|---|---|
| **Language** | Java SE 21 (LTS) | Core OOP, Business Logic, Collections, I/O |
| **Desktop GUI** | Java Swing + FlatLaf 3.4.1 | Modern responsive desktop interface |
| **Web Portal & API** | Built-in Java `HttpServer` + HTML5 / CSS3 / Vanilla JS | Cloud-deployable web application & REST JSON API |
| **Database Connectivity** | JDBC 4.0 (`DriverManager`, `Connection`, `PreparedStatement`, `ResultSet`) | Parameterized SQL queries (SQL-injection safe) |
| **Database Engines** | SQLite 3.45.1 (Default, zero-config) & MySQL Connector/J 8.3.0 | Relational persistence with foreign keys |
| **Architecture** | Model–View–DAO (MVC Layered Pattern) | Separation of UI, Entities, and SQL logic |
| **Containerization** | Docker (`eclipse-temurin:21-jdk-alpine`) & `render.yaml` | Cloud deployment on Render / Railway / Koyeb |
| **Logging** | SLF4J API + Simple 2.0.12 | JDBC driver diagnostics |

---

## 3. Features and Functionalities

1. **Authentication & Security:**
   - Login portal with credential verification via `UserDAO.authenticate()` using `PreparedStatement`.
   - Demo credentials: `admin / admin123` (Admin) and `receptionist / rec123` (Staff).
2. **Patients Module:**
   - Full CRUD operations, live search across Name / Phone / Blood Group, and 1-click CSV export.
3. **Doctors Module:**
   - Manage specialist profiles, qualifications, consultation fees, working days, and toggle `AVAILABLE` / `ON_LEAVE` status.
4. **Appointments Module:**
   - Book appointments by linking existing patients and available doctors using SQL `JOIN` queries, filter by status, and mark `COMPLETED` or `CANCELLED`.
5. **Billing & Invoices Module:**
   - Real-time total calculation (`Consultation + Treatment + Medicine - Discount`), payment tracking (`PAID` / `PENDING`, `CASH` / `CARD` / `UPI`), and formatted printable receipts.
6. **Reports & Analytics Module:**
   - Real-time KPI cards (Total Patients, Doctors, Pending Appointments, Total Revenue) and master CSV export.

---

## 4. System Screenshots

### Desktop Application (Java Swing + FlatLaf)

| Login Screen | Patients Management |
|---|---|
| ![Login Screen](screenshots/01_login_screen.png) | ![Patients Management](screenshots/02_patients_management.png) |

| Doctors Directory | Appointments Schedule |
|---|---|
| ![Doctors Directory](screenshots/03_doctors_directory.png) | ![Appointments Schedule](screenshots/04_appointments_schedule.png) |

| Billing & Invoices | Reports & Analytics |
|---|---|
| ![Billing & Invoices](screenshots/05_billing_invoices.png) | ![Reports & Analytics](screenshots/06_reports_analytics.png) |

### Deployed Web Portal (HTML5 / CSS3 / JS + Java HTTP Server)

| Web Portal Login |
|---|
| ![Web Portal Login](screenshots/07_web_portal_login.png) |

---

## 5. Installation and Execution Instructions

### Prerequisites
- **Java JDK 17 or 21** (Ensure `java` and `javac` are available, or use the bundled `../jdk` path).

### Running the Desktop Application (Windows)
1. **Compile & Package (optional if `MedCarePro.jar` is already built):**
   ```bat
   build.bat
   ```
2. **Launch the Swing Desktop GUI:**
   ```bat
   run.bat
   ```
   Or via command line:
   ```bash
   java -jar MedCarePro.jar
   ```

### Running the Web Application Locally
```bat
run_web.bat
```
Or via command line:
```bash
java -cp "bin:lib/*" com.medcare.web.WebServer
```
Then open **http://localhost:8080** in any web browser.

### Running Automated System Verification
```bat
test_system.bat
```

### Deploying to Cloud (Render / Railway / Koyeb via Docker)
This repository includes a production-ready [`Dockerfile`](Dockerfile) and [`render.yaml`](render.yaml):
1. Push this repository to **GitHub**.
2. On **Render.com**, click **New + -> Web Service** (or **Blueprint**), connect your GitHub repo, and select **Docker** runtime (Free plan).
3. Render builds the container (`javac` + `WebServer`), binds `$PORT`, and runs health checks on `/api/health`.

---

## 6. Database Configuration and Setup Details

### Option A: Default Embedded SQLite (Zero Configuration)
- Configured by default in `resources/db.properties` (`db.type=sqlite`).
- Automatically creates `medcare.db` on first startup via `DatabaseConfig.initializeDatabase()` with all 5 tables (`users`, `doctors`, `patients`, `appointments`, `bills`) and sample seed data.

### Option B: MySQL Server Setup
1. Start MySQL Server and execute `resources/schema.sql` (adapt `AUTOINCREMENT` to `AUTO_INCREMENT` or let `DatabaseConfig.initializeDatabase()` create tables automatically after creating the empty database):
   ```sql
   CREATE DATABASE medcare_db;
   ```
2. Update `resources/db.properties`:
   ```properties
   db.type=mysql
   mysql.url=jdbc:mysql://localhost:3306/medcare_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   mysql.user=root
   mysql.password=your_password
   ```
   *(Cloud deployments can also set environment variables `DB_TYPE`, `MYSQL_URL`, `MYSQL_USER`, `MYSQL_PASSWORD`.)*
3. Rebuild (`build.bat`) and launch (`run.bat` or `run_web.bat`).

---

## 7. Project Folder Structure

```
MedCarePro/
├── src/com/medcare/
│   ├── Main.java                       # Swing Desktop Entry Point
│   ├── config/DatabaseConfig.java      # JDBC Connection & Schema Initializer
│   ├── model/                          # POJO Entities (User, Patient, Doctor, Appointment, Bill)
│   ├── dao/                            # JDBC Data Access Objects
│   ├── ui/                             # Java Swing + FlatLaf Panels
│   ├── web/                            # Embedded Java HttpServer & JsonUtil
│   └── test/                           # SystemTest & ScreenshotCapture
├── resources/
│   ├── db.properties                   # Database configuration
│   ├── schema.sql                      # SQL DDL & initial data
│   └── web/                            # Web Portal (index.html, style.css, app.js)
├── lib/                                # JDBC Drivers, FlatLaf, SLF4J JARs
├── screenshots/                        # Application UI Screenshots
├── Dockerfile                          # Cloud Container Build
├── render.yaml                         # Render Blueprint Configuration
├── build.bat / run.bat / run_web.bat   # Build & Execution Scripts
└── README.md                           # Project Documentation
```

---

## 8. Submission Links
- **GitHub Repository URL:** `<ADD_YOUR_GITHUB_REPO_URL_HERE>`
- **Deployed Live Application URL:** `<ADD_YOUR_DEPLOYED_URL_HERE>`
