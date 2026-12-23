# Database Setup Guide — Campus Placement Management Portal

Database name: **`campus_placement_portal`** (MySQL 8.0+)

## Option A — Automatic Setup (Recommended)
1. Ensure MySQL 8 is running (`services.msc` → `MySQL80` → **Running**).
2. Double-click **`setup.bat`** in the project root folder and enter your MySQL username and password.
3. Double-click **`START.bat`**.
   - Spring Boot connects to `localhost:3306`, automatically creates `campus_placement_portal` if missing, builds/updates all 13 tables via Hibernate, and seeds demo accounts + sample records via `DataInitializer`.

## Option B — Manual Setup via MySQL Workbench
1. Open **MySQL Workbench** and connect to your local MySQL 8 server (`localhost:3306`).
2. Open and execute **`database/schema.sql`** (creates database `campus_placement_portal` and all 13 normalized tables with PKs, FKs, unique constraints, and indexes).
3. Open and execute **`database/sample_data.sql`** (loads realistic departments, companies, drives, eligibility criteria, students, recruiters, applications, interviews, placement results, notifications, and BCrypt-hashed demo user accounts).
4. Set `app.seed.enabled=false` in `application-local.properties` if you want to skip Java-side seeding after manual SQL import (it is also safe to leave `true`, since `DataInitializer` automatically skips seeding when `users` is non-empty).

## Option C — Command Line Import
```powershell
mysql -u root -p < database\schema.sql
mysql -u root -p < database\sample_data.sql
```

## Database Tables (13)
| # | Table | Purpose |
|---|---|---|
| 1 | `users` | Login credentials, BCrypt passwords, roles, account status |
| 2 | `departments` | Academic departments & courses |
| 3 | `students` | Student profile, marks (10th/12th/CGPA), backlogs, approval & placement status |
| 4 | `companies` | Corporate partner profiles |
| 5 | `recruiters` | Recruiter links to companies & admin approval status |
| 6 | `placement_officers` | Placement cell coordinator accounts |
| 7 | `resumes` | Uploaded PDF resume metadata & storage filenames |
| 8 | `placement_drives` | Job opportunities, CTC, dates, status |
| 9 | `eligibility_criteria` | Minimum 10th/12th/CGPA, max backlogs, allowed depts/years per drive |
| 10 | `applications` | Student applications with unique `(drive_id, student_id)` constraint |
| 11 | `interviews` | Scheduled aptitude/GD/technical/HR rounds & results |
| 12 | `notifications` | Personal and role-broadcast alerts |
| 13 | `placement_results` | Final selections, offered package, offer letter ref, joining date |

## Demo Accounts
| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Student (Approved) | `student` | `student123` |
| Recruiter (Approved) | `recruiter` | `recruiter123` |
| Recruiter (Pending Approval) | `recruiter_pending` | `recruiter123` |
| Placement Officer | `officer` | `officer123` |
