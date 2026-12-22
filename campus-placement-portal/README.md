# UniPlace — Campus Placement Management Portal

A full-stack, responsive **Campus Placement Management Portal** built with **Java 21, Spring Boot 3.2.5, Spring MVC, Spring Data JPA, Spring Security, Thymeleaf, Bootstrap 5, Chart.js, and MySQL 8**.

---

## 1. Technology Stack

| Layer | Technologies |
|---|---|
| **Frontend** | HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons, Chart.js, Thymeleaf |
| **Backend** | Java 21, Spring Boot 3.2.5, Spring MVC, Spring Data JPA, Spring Security 6, Bean Validation, REST APIs |
| **Database** | MySQL 8 (`campus_placement_portal`) |
| **Build & Tools** | Maven, Visual Studio Code, MySQL Workbench |

---

## 2. Database Setup (MySQL Workbench)

1. Open **MySQL Workbench** and connect to your local MySQL 8 server (`localhost:3306`).
2. Either run the SQL script manually:
   - Open `database/schema.sql` and execute it to create the `campus_placement_portal` database and all 13 normalized tables.
   - Or simply let Spring Boot create the database and tables automatically via `createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update`.
3. Update your MySQL credentials in `src/main/resources/application.properties` (or pass environment variables `DB_USERNAME` and `DB_PASSWORD`):
   ```properties
   spring.datasource.username=${DB_USERNAME:root}
   spring.datasource.password=${DB_PASSWORD:root}
   ```

### Included Database Tables (13)
1. `users`
2. `departments`
3. `students`
4. `companies`
5. `recruiters`
6. `placement_officers`
7. `resumes`
8. `placement_drives`
9. `eligibility_criteria`
10. `applications`
11. `interviews`
12. `notifications`
13. `placement_results`

---

## 3. Running the Project

From inside the `campus-placement-portal/` folder:

```powershell
# Compile and run automated tests (uses H2 in-memory profile)
mvn test

# Run the application against MySQL 8
mvn spring-boot:run
```

Then open your browser at: **http://localhost:8080**

> On first launch against an empty database, `DataInitializer` automatically seeds realistic departments, companies, drives, applications, interviews, results, notifications, and demo user accounts so you can immediately explore every dashboard. Set `app.seed.enabled=false` in `application.properties` if you want a completely blank database.

---

## 4. Demo Login Accounts

Each role has its own dedicated login portal with role-verification:

| Role | Login URL | Username | Password |
|---|---|---|---|
| **Student** | `/student/login` | `student` | `student123` |
| **Recruiter (Approved)** | `/recruiter/login` | `recruiter` | `recruiter123` |
| **Recruiter (Pending Approval)** | `/recruiter/login` | `recruiter_pending` | `recruiter123` |
| **Placement Officer** | `/officer/login` | `officer` | `officer123` |
| **Administrator** | `/admin/login` | `admin` | `admin123` |

---

## 5. Key Features

- **4 Role-Based Dashboards:** Student, Recruiter, Placement Officer, and Administrator with strict Spring Security RBAC and BCrypt password encryption.
- **Smart Eligibility Checker:** Automatically validates 10th %, 12th %, CGPA, active backlogs, department, and academic year against each drive's criteria — displaying a pass/fail breakdown to students and Eligible vs. Ineligible lists to Placement Officers.
- **PDF Resume Management:** Secure upload (max 5 MB, `.pdf` validation, UUID storage), inline preview, and authorized download for students, recruiters, officers, and admins.
- **Application Progress Tracking:** Visual stepper tracking `APPLIED → UNDER_REVIEW → SHORTLISTED → INTERVIEW_SCHEDULED → SELECTED / REJECTED`.
- **Automated Notifications:** Generated on drive creation (notifies eligible students), applications, status updates, interview scheduling, result declarations, and recruiter approval workflows.
- **Placement Analytics & Reports:** Live Chart.js visualizations powered by `/api/analytics/summary`, multi-filter report tables, print view, and one-click CSV export (`/reports/export`).

---

## 6. REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/public/summary` | Public live KPI summary for home page |
| `GET` | `/api/analytics/summary` | Full analytics dataset (department, status, company charts) |
| `GET` | `/api/drives` | Filterable drives JSON (`keyword`, `minPackage`, `status`, `companyId`) |
| `GET` | `/api/drives/{id}` | Single drive details JSON |
| `GET` | `/api/drives/{id}/eligibility` | Student smart eligibility breakdown JSON |
| `GET` | `/api/companies` | List all recruiting companies |
| `GET` | `/api/notifications/unread-count` | Unread notification count for current user |
| `POST` | `/api/notifications/{id}/read` | Mark notification as read |
