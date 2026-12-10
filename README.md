# Job Portal System

**Full Stack AI-powered Job Portal** — a multi-module microservices system built with **Java 21** and **Spring Boot 4.2.0**.

Candidates can sign up, build and manage resumes (including personal info, summary, and work experience), while employers can create company profiles and post jobs. Jobseekers can search and filter jobs. All services communicate over HTTP and authenticate requests using JWT (with the `X-User-Id` header).

---

## What it does

| Capability | Who uses it |
|------------|-------------|
| User signup & login with JWT auth | Candidates, employers, admins |
| User profile management (role: candidate / employer / admin) | All users |
| Company profiles (size, type, industry, status, social links) | Employers |
| Create, publish, close, and delete job listings | Employers |
| Search and filter jobs (category, skill, tag, location, salary) | Candidates |
| Admin view of all jobs | Admins |
| Create and manage resumes (personal info, summary, work experience) | Candidates |
| Set a default resume, view "my resumes", delete resumes | Candidates |

---

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Cloud / infra | Spring Cloud 2026.0.0 (Discovery, Config Server, Gateway) |
| Build | Maven (multi-module) |
| Persistence | Spring Data JPA / Hibernate (DDL auto: update) |
| Authentication | JWT (JJWT 0.13.0) |
| Validation | Spring Boot Starter Validation |
| Lombok | 1.18.46 (boilerplate reduction) |
| Packaging | JAR (Jib plugin configured for container images) |

---

## Module structure

```
job-portal-system/
├── pom.xml                              # Parent POM + dependency management
├── cloud/                               # Cloud infrastructure (Discovery, Config Server, Gateway)
├── common-lib/                          # Shared library (enums, exceptions, DTOs)
└── services/                            # Business microservices
    ├── job-portal-user-service          # Auth & user accounts (port 5001)
    ├── job-portal-company-service       # Company profiles
    ├── job-portal-job-service           # Job listings, search, categories, skills, tags
    └── job-portal-resume-service        # Candidate resumes & work experience
```

### `Cloud`
Cloud infrastructure module. It is the parent for infrastructure concerns such as **service discovery, config server, and API gateway**. It currently defines the module structure with no sub-modules yet.

### `Common-lib` (`job-portal-common`)
Shared library used by **all services**. Contains:
- **Enums**: `UserRole`, `UserStatus`, `JobType`, `WorkMode`, `ExperienceLevel`, `JobStatus`, `CompanySize`, `CompanyType`, `IndustryType`, `CompanyStatus`, `SocialPlatform`, and others
- **DTOs/responses**: `ApiResponse`, `UserResponse`, `CompanyResponse`, `SocialLinkResponse`, `ResumeResponse`, `PersonalInfoResponse`
- **Requests**: `CompanyRequest`
- Validation and Lombok setup

### `Services` (`job-portal-services`)
Parent module for the four business microservices:

- **job-portal-user-service** — Authentication (`/auth/signup`, `/auth/login`) and user CRUD. Issues JWT tokens on signup/login.
- **job-portal-company-service** — Company profile management (create, update, social links, company metadata).
- **job-portal-job-service** — Job CRUD, publish/close/delete, employer and admin job listings, plus job categories, skills, and tags with search support.
- **job-portal-resume-service** — Resume CRUD, personal info, summary updates, default-resume selection, and work-experience management.

Services identify the caller via the `X-User-Id` request header rather than a shared session.

---

Each service is a standalone Spring Boot app and can be run independently. The `cloud` module provides the infrastructure pieces when its sub-modules are added.
