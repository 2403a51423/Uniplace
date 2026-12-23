# UniPlace — Campus Placement Management Portal

A **fully functional, standalone, offline-ready** Campus Placement Management Portal built with **Java 21, Spring Boot 3.2.5, Spring MVC, Spring Data JPA, Spring Security, Thymeleaf, Bootstrap 5, Chart.js, and MySQL 8**.

Designed to run directly on any Windows PC via **`localhost:8080`** with zero cloud hosting, zero external APIs, and zero CDN/internet dependency after installation.

---

## 1. Quick Start on Windows (3 Steps)

1. **Ensure Prerequisites Are Installed (once per PC):**
   - **Java 21 LTS** (Eclipse Temurin JDK 21 or Oracle JDK 21): https://adoptium.net/temurin/releases/?version=21
   - **MySQL 8.0 Server** (and optionally MySQL Workbench): https://dev.mysql.com/downloads/installer/
     - Ensure the Windows service **`MySQL80`** is running.
2. **Run `setup.bat`** (double-click):
   - Verifies Java 21 and MySQL 8.
   - Asks for your local MySQL username/password and saves them locally to `application-local.properties`.
   - Optionally runs `database\schema.sql` and `database\sample_data.sql` for you.
   - Builds `target\campus-placement-portal-1.0.0.jar` if not already built.
3. **Run `START.bat`** (double-click):
   - Starts the server on `http://localhost:8080` in the background (logs saved to `logs\server.log`).
   - Waits until the server responds `200 OK`, then **automatically opens your default browser**.
   - To stop safely anytime, double-click **`STOP.bat`**.

---

## 2. Transferring the Project to Another Windows PC

1. Copy the entire `campus-placement-portal` folder (including `target\campus-placement-portal-1.0.0.jar` and `src\main\resources\static\vendor\`) to the other Windows PC.
   - All frontend assets (**Bootstrap 5.3.3**, **Bootstrap Icons 1.11.3**, and **Chart.js 4.4.4**) are **bundled locally** inside `src/main/resources/static/vendor/`, so the app works completely offline without internet!
   - The standalone executable JAR in `target/` means **Maven is NOT required** on the target PC — only Java 21 and MySQL 8!
2. On the new PC, install Java 21 and MySQL 8 (if not already installed).
3. Double-click **`setup.bat`** to enter that PC's MySQL credentials (saved to `application-local.properties`).
4. Double-click **`START.bat`** — the portal launches and opens in the browser immediately!

---

## 3. Demo Login Accounts

Each role has its own dedicated login portal with role verification and one-click autofill buttons:

| Role | Login URL | Username | Password | Status |
|---|---|---|---|---|
| **Admin** | `/admin/login` | `admin` | `admin123` | Active |
| **Student** | `/student/login` | `student` | `student123` | Approved (`Aarav Sharma`) |
| **Recruiter** | `/recruiter/login` | `recruiter` | `recruiter123` | Approved (`TCS Digital`) |
| **Recruiter (Pending)** | `/recruiter/login` | `recruiter_pending` | `recruiter123` | Pending Admin Approval |
| **Placement Officer** | `/officer/login` | `officer` | `officer123` | Active *(bonus preserved role)* |

Additional seeded student accounts (password `student123`): `diya.verma`, `kabir.singh`, `sneha.patel`, `aditya.nair` (pending), `isha.gupta`, `vikas.reddy`, `neha.kapoor` (pending).

---

## 4. Roles & Complete Features

### Admin Portal (`/admin/**`)
- **Main Dashboard:** Displays Total Registered Students, Total Companies, Active Drives, Total Applications, Students Placed, Placement Percentage, Pending Student & Recruiter Approvals, Recent Activities, Upcoming Interviews, and **3 interactive Chart.js charts** (Department-wise Placements, Application Funnel, Top Recruiting Companies).
- **Student Management:** Filter by department, academic year, placement status, and approval status; search & sort; **Approve, Reject, or Delete** student registrations.
- **Company Management:** Full Add / Edit / Delete CRUD.
- **Placement Drives & Eligibility Criteria:** Create, Edit, Delete drives and eligibility rules; inspect **Eligible vs. Ineligible** student breakdown per drive.
- **Applications, Interviews & Placement Results:** Monitor applications, update shortlist/reject statuses, schedule rounds, publish results & offers.
- **Users, Recruiter Approvals, Placement Officers, Departments, Notifications & Reports:** Full account toggle, recruiter approval/rejection, department/course management, broadcasts, print-ready reports, and CSV export (`/reports/export`).

### Student Portal (`/student/**`)
- Self-registration with academic details (10th %, 12th %, CGPA, active backlogs) & BCrypt password hashing.
- Clear registration status banner (`PENDING` / `APPROVED` / `REJECTED`).
- Personal & academic profile management + **secure PDF resume upload** (validates `.pdf` extension, MIME type, 5 MB limit, and `%PDF-` magic header bytes!), inline preview, download & delete.
- Browse, search, and filter placement drives; **Smart Eligibility Checker** with per-criterion pass/fail breakdown.
- Apply to eligible drives (blocks duplicate applications, unapproved students, and closed drives).
- Track applications with visual status stepper, view scheduled interviews, selection results, history, and notifications.

### Company / Recruiter Portal (`/recruiter/**`)
- Self-registration (activated after Admin approval) & company profile management.
- Post, edit, and delete placement drives with custom eligibility criteria (eligible students notified automatically).
- Review applicants, download candidate PDF resumes *(strictly restricted to applicants of the recruiter's own company)*, shortlist/reject candidates, schedule interviews, record feedback, and declare final selection results.
- View complete recruitment history and notifications.

---

## 5. Local Database Scripts (`database/`)

- **`database/schema.sql`** — Creates `campus_placement_portal` and all **13 normalized MySQL 8 tables** with PKs, FKs, unique constraints, and indexes.
- **`database/sample_data.sql`** — Populates departments, companies, drives, eligibility criteria, users (BCrypt hashed), students, recruiters, applications, interviews, placement results, and notifications.
- **`database/DATABASE_SETUP.md`** — Step-by-step MySQL Workbench & CLI setup instructions.

---

## 6. Windows Launcher Files

| File | Purpose |
|---|---|
| `setup.bat` | Checks Java 21 & MySQL 8, writes `application-local.properties`, optionally initializes DB, and builds JAR if missing |
| `START.bat` | Starts server locally on port `8080`, logs to `logs\server.log`, waits until ready, and auto-opens default browser |
| `STOP.bat` | Safely terminates the running server PID (and any stray Java process on port `8080`) |

---

## 7. Security & Validation Highlights
- **BCrypt password hashing** (`BCryptPasswordEncoder`).
- **Spring Security 6 RBAC** preventing cross-role access (`/admin/**`, `/officer/**`, `/recruiter/**`, `/student/**`).
- **Dedicated role-verified login portals** (prevents logging into the wrong portal).
- **Session management:** HTTP-only session cookie, 30-min timeout, session fixation migration, expired session redirect.
- **File upload hardening:** Extension + content type + `%PDF-` magic header check + 5 MB cap + UUID filenames + path-traversal protection + company-scoped recruiter resume authorization.
- **Database constraints:** Unique `(drive_id, student_id)` preventing duplicate applications even under concurrency.
- **Polished UI confirmation modals** for destructive/reject actions & **sortable tables**.

---

## 8. Troubleshooting

| Issue | Solution |
|---|---|
| Browser shows "Can't reach localhost:8080" | Double-click `START.bat`. If it fails, check `logs\server.log`. |
| `Access denied for user 'root'@'localhost'` | Your MySQL password in `application-local.properties` does not match MySQL 8. Re-run `setup.bat` and enter the right password. |
| `MySQL80` service not running | Open Windows Services (`services.msc`), locate `MySQL80`, and click **Start**. |
| `java is not recognized` | Install Java 21 LTS and restart your PC or Command Prompt. |
| Want to reset demo data | Drop database `campus_placement_portal` in MySQL Workbench and double-click `START.bat` (auto-recreates and seeds). |

---

## 9. Run on Any Server (Linux / macOS / Docker / Cloud)

This project is pre-configured with environment variables (`PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_SEED_ENABLED`, `UPLOAD_DIR`) so it runs smoothly on **every server** straight from GitHub without changing code:

### Option A — Docker Compose (Recommended for Any Server)
Starts **MySQL 8.0** (auto-imports `schema.sql` and `sample_data.sql`) + the **Spring Boot app** in one command:
```bash
cd campus-placement-portal
docker compose up --build -d
```
Open **http://localhost:8080** (or `http://<server-ip>:8080`). To stop: `docker compose down`.

### Option B — Linux / macOS Shell Scripts
```bash
cd campus-placement-portal
chmod +x start.sh stop.sh
DB_USERNAME=root DB_PASSWORD=YOUR_PASSWORD ./start.sh
# Stop safely:
./stop.sh
```

### Option C — Manual Build, Test & Run
```powershell
# Run automated test suite (uses H2 in-memory profile, no MySQL needed)
mvn test

# Build standalone offline executable JAR
mvn clean package -DskipTests

# Run with environment variables (no hardcoded passwords!)
java -jar target/campus-placement-portal-1.0.0.jar
```

### Configuration Template
Copy `application-local.properties.example` → `application-local.properties` (gitignored) to override database settings locally without committing credentials.

### GitHub Repository
- Remote URL: https://github.com/2403a51423/Campus-Placement-Management-Portal
