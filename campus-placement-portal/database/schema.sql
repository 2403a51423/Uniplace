-- ============================================================================
-- Campus Placement Management Portal - MySQL 8 Database Schema
-- Database: campus_placement_portal
-- Run this script in MySQL Workbench if you wish to initialize tables manually.
-- Spring Boot JPA (ddl-auto=update) also creates/updates these tables automatically.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS campus_placement_portal
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campus_placement_portal;

-- 1. users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL COMMENT 'STUDENT, RECRUITER, OFFICER, ADMIN',
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

-- 2. departments
CREATE TABLE IF NOT EXISTS departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    code VARCHAR(20) NOT NULL UNIQUE,
    hod_name VARCHAR(120),
    courses VARCHAR(500) COMMENT 'Comma-separated courses offered by this department',
    description TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3. students
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    department_id BIGINT NOT NULL,
    roll_number VARCHAR(40) NOT NULL UNIQUE,
    course VARCHAR(100) NOT NULL,
    academic_year VARCHAR(20) NOT NULL COMMENT 'e.g., 2025-2026',
    tenth_percentage DECIMAL(5,2),
    twelfth_percentage DECIMAL(5,2),
    cgpa DECIMAL(4,2),
    active_backlogs INT NOT NULL DEFAULT 0,
    skills VARCHAR(500),
    address VARCHAR(300),
    date_of_birth DATE,
    gender VARCHAR(20),
    linkedin_url VARCHAR(255),
    github_url VARCHAR(255),
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, APPROVED, REJECTED',
    placement_status VARCHAR(20) NOT NULL DEFAULT 'UNPLACED' COMMENT 'UNPLACED, PLACED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_students_dept FOREIGN KEY (department_id) REFERENCES departments(id),
    INDEX idx_students_dept (department_id),
    INDEX idx_students_status (placement_status),
    INDEX idx_students_year (academic_year)
) ENGINE=InnoDB;

-- 4. companies
CREATE TABLE IF NOT EXISTS companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    industry VARCHAR(100),
    website VARCHAR(255),
    location VARCHAR(150),
    description TEXT,
    logo_url VARCHAR(255),
    hr_email VARCHAR(120),
    hr_phone VARCHAR(25),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 5. recruiters
CREATE TABLE IF NOT EXISTS recruiters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    company_id BIGINT NOT NULL,
    designation VARCHAR(100),
    approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, APPROVED, REJECTED',
    approved_by VARCHAR(120),
    approved_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recruiters_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_recruiters_company FOREIGN KEY (company_id) REFERENCES companies(id)
) ENGINE=InnoDB;

-- 6. placement_officers
CREATE TABLE IF NOT EXISTS placement_officers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    department_id BIGINT,
    employee_id VARCHAR(40) NOT NULL UNIQUE,
    designation VARCHAR(100),
    office_location VARCHAR(120),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_officers_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_officers_dept FOREIGN KEY (department_id) REFERENCES departments(id)
) ENGINE=InnoDB;

-- 7. resumes
CREATE TABLE IF NOT EXISTS resumes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL UNIQUE,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resumes_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    INDEX idx_resumes_student (student_id)
) ENGINE=InnoDB;

-- 8. placement_drives
CREATE TABLE IF NOT EXISTS placement_drives (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    department_id BIGINT,
    created_by_user_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    job_role VARCHAR(120) NOT NULL,
    job_description TEXT NOT NULL,
    job_type VARCHAR(40) NOT NULL DEFAULT 'Full-Time' COMMENT 'Full-Time, Internship, PPO',
    location VARCHAR(150),
    salary_package DECIMAL(10,2) NOT NULL COMMENT 'Annual CTC in LPA',
    academic_year VARCHAR(20) NOT NULL,
    drive_date DATE NOT NULL,
    application_deadline DATE NOT NULL,
    max_applicants INT,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN' COMMENT 'UPCOMING, OPEN, CLOSED, COMPLETED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_drives_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    CONSTRAINT fk_drives_dept FOREIGN KEY (department_id) REFERENCES departments(id),
    CONSTRAINT fk_drives_creator FOREIGN KEY (created_by_user_id) REFERENCES users(id),
    INDEX idx_drives_status (status),
    INDEX idx_drives_year (academic_year),
    INDEX idx_drives_deadline (application_deadline)
) ENGINE=InnoDB;

-- 9. eligibility_criteria
CREATE TABLE IF NOT EXISTS eligibility_criteria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT NOT NULL UNIQUE,
    min_tenth_percentage DECIMAL(5,2) NOT NULL DEFAULT 60.00,
    min_twelfth_percentage DECIMAL(5,2) NOT NULL DEFAULT 60.00,
    min_cgpa DECIMAL(4,2) NOT NULL DEFAULT 6.00,
    max_backlogs INT NOT NULL DEFAULT 0,
    allowed_departments VARCHAR(500) COMMENT 'Comma-separated department codes or ALL',
    allowed_years VARCHAR(200) COMMENT 'Comma-separated academic years or ALL',
    additional_requirements TEXT,
    CONSTRAINT fk_eligibility_drive FOREIGN KEY (drive_id) REFERENCES placement_drives(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 10. applications
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    resume_id BIGINT,
    status VARCHAR(30) NOT NULL DEFAULT 'APPLIED'
        COMMENT 'APPLIED, UNDER_REVIEW, SHORTLISTED, INTERVIEW_SCHEDULED, SELECTED, REJECTED',
    eligibility_passed BOOLEAN NOT NULL DEFAULT TRUE,
    eligibility_remarks VARCHAR(500),
    cover_note TEXT,
    recruiter_remarks TEXT,
    applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_application_drive_student (drive_id, student_id),
    CONSTRAINT fk_applications_drive FOREIGN KEY (drive_id) REFERENCES placement_drives(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_resume FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE SET NULL,
    INDEX idx_applications_status (status)
) ENGINE=InnoDB;

-- 11. interviews
CREATE TABLE IF NOT EXISTS interviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    round_name VARCHAR(120) NOT NULL,
    round_type VARCHAR(30) NOT NULL COMMENT 'APTITUDE, GROUP_DISCUSSION, TECHNICAL, HR',
    scheduled_at DATETIME NOT NULL,
    mode VARCHAR(20) NOT NULL DEFAULT 'ONLINE' COMMENT 'ONLINE, OFFLINE',
    venue_or_link VARCHAR(300),
    interviewer_name VARCHAR(120),
    feedback TEXT,
    result VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, PASSED, FAILED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_interviews_application FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    INDEX idx_interviews_scheduled (scheduled_at)
) ENGINE=InnoDB;

-- 12. notifications
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT COMMENT 'NULL means broadcast notification',
    target_role VARCHAR(20) COMMENT 'ALL, STUDENT, RECRUITER, OFFICER, ADMIN',
    title VARCHAR(180) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(30) NOT NULL DEFAULT 'ANNOUNCEMENT'
        COMMENT 'DRIVE, DEADLINE, SHORTLIST, INTERVIEW, RESULT, ANNOUNCEMENT, SYSTEM',
    related_drive_id BIGINT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_notifications_drive FOREIGN KEY (related_drive_id) REFERENCES placement_drives(id) ON DELETE SET NULL,
    INDEX idx_notifications_user_read (user_id, is_read),
    INDEX idx_notifications_role (target_role)
) ENGINE=InnoDB;

-- 13. placement_results
CREATE TABLE IF NOT EXISTS placement_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    drive_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    result_status VARCHAR(25) NOT NULL COMMENT 'SELECTED, REJECTED, WAITLISTED, OFFER_ACCEPTED, OFFER_DECLINED',
    offered_package DECIMAL(10,2),
    offer_letter_ref VARCHAR(80),
    joining_date DATE,
    remarks TEXT,
    declared_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_results_application FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    CONSTRAINT fk_results_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_results_drive FOREIGN KEY (drive_id) REFERENCES placement_drives(id) ON DELETE CASCADE,
    CONSTRAINT fk_results_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    INDEX idx_results_status (result_status)
) ENGINE=InnoDB;
