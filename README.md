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
| Create and manage resumes (personal info, summary, work experience, education, skills, projects, etc.) | Candidates |
| Set a default resume, view "my resumes", delete resumes | Candidates |
| Apply for jobs, withdraw, track status, star, and AI-screen applications | Candidates, employers |
| Save / bookmark jobs | Candidates |
| AI resume summary, cover letter, content improvement, job description, skill suggestions, interview questions, and natural-language job search | Candidates, employers |
| Admin management of users, companies, jobs, categories, skills, and tags | Admins |

---

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Cloud / infra | Spring Cloud 2026.0.0 (Discovery, Config Server, Gateway) |
| Build | Maven (multi-module) |
| Persistence | Spring Data JPA / Hibernate (DDL auto: update) |
| Authentication | JWT (JJWT 0.13.0) via API Gateway |
| AI | Google Gemini (`gemini-2.5-flash-lite`) |
| Validation | Spring Boot Starter Validation |
| Lombok | 1.18.46 (boilerplate reduction) |
| Packaging | JAR (Jib plugin configured for container images) |

---

## Module structure

```
job-portal-system/
├── pom.xml                              # Parent POM + dependency management
├── cloud/                               # Cloud infrastructure
│   ├── job-portal-service-registry      # Eureka Server (port 8761)
│   ├── job-portal-config-server         # Spring Cloud Config Server (port 8888)
│   └── job-portal-api-gateway           # Spring Cloud Gateway MVC + JWT auth
├── common-lib/                          # Shared library (enums, DTOs)
└── services/                            # Business microservices
    ├── job-portal-user-service          # Auth & user accounts
    ├── job-portal-company-service       # Company profiles
    ├── job-portal-job-service           # Job listings, search, categories, skills, tags
    ├── job-portal-resume-service        # Candidate resumes & sections
    ├── job-portal-application-service   # Job applications & screening workflow
    ├── job-portal-preferences           # Saved jobs
    └── job-portal-ai-service            # Gemini-powered resume, job, search & screening AI
```

### `Cloud`
Infrastructure modules:
- **job-portal-service-registry** — Eureka service discovery (port `8761`).
- **job-portal-config-server** — Centralized Git-backed config server (port `8888`).
- **job-portal-api-gateway** — Routes traffic to microservices, validates JWTs, and overwrites `X-User-Id`, `X-User-Email`, and `X-User-Role` headers.

### `Common-lib` (`job-portal-common`)
Shared library used by **all services**. Contains:
- **Enums**: `UserRole`, `UserStatus`, `JobType`, `WorkMode`, `ExperienceLevel`, `JobStatus`, `CompanySize`, `CompanyType`, `IndustryType`, `CompanyStatus`, `SocialPlatform`, and others
- **DTOs/responses**: `ApiResponse`, `UserResponse`, `CompanyResponse`, `SocialLinkResponse`, `ResumeResponse`, `PersonalInfoResponse`
- **Requests**: `CompanyRequest`
- Validation and Lombok setup

### `Services` (`job-portal-services`)
Parent module for the seven business microservices:

- **job-portal-user-service** — Authentication (`/auth/signup`, `/auth/login`) and user CRUD. Issues JWT tokens on signup/login.
- **job-portal-company-service** — Company profile management (create, update, social links, company metadata).
- **job-portal-job-service** — Job CRUD, publish/close/delete, admin job listings, plus job categories, skills, and tags with search support.
- **job-portal-resume-service** — Resume CRUD, personal info, summary updates, default-resume selection, and work-experience management.
- **job-portal-application-service** — Application submission, status tracking, withdrawal, starring, and AI screening integration.
- **job-portal-preferences** — Candidate saved-jobs management.
- **job-portal-ai-service** — Gemini-powered resume summary, cover letter, job description, interview questions, application screening, and natural-language job search.

## Configuration / Environment Variables

Set these environment variables (or configure them in Config Server) before running in shared/production environments:

- `JWT_SECRET` — Shared HMAC signing secret (at least 32 bytes) used by `job-portal-user-service` and `job-portal-api-gateway`.
- `GEMINI_API_KEY` — Google Gemini API key required by `job-portal-ai-service`.
- `GEMINI_MODEL` — Optional override (defaults to `gemini-2.5-flash-lite`).

---

## Startup Order

1. `job-portal-service-registry` (port `8761`)
2. `job-portal-config-server` (port `8888`)
3. Business services: `user`, `company`, `job`, `resume`, `application`, `preferences`, `ai`
4. `job-portal-api-gateway`

---

## API Gateway Routes

| Prefix | Target Service | Auth |
|--------|----------------|------|
| `/auth/**` | `job-portal-user-service` | Public |
| `/api/user/**`, `/api/users/**` | `job-portal-user-service` | JWT (`ROLE_ADMIN` for user management) |
| `/api/companies/**` | `job-portal-company-service` | `GET` public (except `/my`); writes JWT; verify/deactivate `ROLE_ADMIN` |
| `/api/jobs/**`, `/api/job-categories/**`, `/api/job-skills/**`, `/api/job-tags/**` | `job-portal-job-service` | `GET` public (except `/api/jobs/admin/**`); job writes JWT; metadata writes & admin `ROLE_ADMIN` |
| `/api/resume/**` | `job-portal-resume-service` | JWT |
| `/api/applications/**` | `job-portal-application-service` | JWT |
| `/api/preferences/**` | `job-portal-preferences` | JWT |
| `/api/ai/**` | `job-portal-ai-service` | JWT |
