# LabSure LIMS — System Architecture & Database Design

## 1. High-Level Architecture

LabSure separates the **production application** (`backend/` + `frontend/` + MySQL 8) from the **independent QA automation framework** (`qa-automation/`), orchestrated by **Docker Compose** and **GitHub Actions CI/CD**.

```mermaid
flowchart LR
    subgraph Client["Presentation Tier"]
        UI["React 18 + TypeScript + Vite<br/>Tailwind CSS + Recharts<br/>Nginx (Docker)"]
    end

    subgraph App["Application Tier"]
        API["Spring Boot 3.4 REST API<br/>Spring Security + JWT<br/>JPA/Hibernate + OpenPDF<br/>Swagger / OpenAPI 3"]
    end

    subgraph Data["Data Tier"]
        DB[("MySQL 8.0<br/>13 Normalized Tables<br/>FK / UK / CHECK / Indexes")]
    end

    subgraph QA["Independent QA Automation Tier"]
        SEL["Selenium WebDriver + TestNG<br/>Cucumber BDD + POM"]
        RA["REST Assured + JSON Schema<br/>Postman Collection"]
        JDBC["Java JDBC Validator<br/>20 SQL Integrity Queries"]
        ALLURE["Allure Reports<br/>Screenshots on Failure"]
    end

    UI -->|HTTPS / Axios + JWT| API
    API -->|JDBC / HikariCP| DB
    SEL -->|Headless Chrome| UI
    RA -->|HTTP / JSON| API
    JDBC -->|SQL Verification| DB
    SEL --> ALLURE
    RA --> ALLURE
    JDBC --> ALLURE
```

---

## 2. Sample Lifecycle State Machine

Strict server-side transition enforcement guarantees regulatory-style traceability and segregation of duties.

```mermaid
stateDiagram-v2
    [*] --> REGISTERED: Admin registers sample (LS-YYYY-NNNN)
    REGISTERED --> ASSIGNED: Admin assigns to Technician
    ASSIGNED --> IN_PROGRESS: Technician starts testing
    IN_PROGRESS --> SUBMITTED_FOR_REVIEW: Technician submits results
    SUBMITTED_FOR_REVIEW --> APPROVED: Reviewer approves (not self)
    SUBMITTED_FOR_REVIEW --> REJECTED: Reviewer rejects (reason required)
    REJECTED --> IN_PROGRESS: Technician revises and retests
    APPROVED --> COMPLETED: Approved PDF Report generated
    COMPLETED --> [*]
```

---

## 3. Authentication & Authorization Flow

```mermaid
sequenceDiagram
    participant U as User (Browser / API Client)
    participant F as React Frontend
    participant S as Spring Security + JWT Filter
    participant C as AuthController
    participant D as MySQL 8

    U->>F: Submit email/username & password
    F->>C: POST /api/auth/login
    C->>D: Lookup user & verify BCrypt hash
    D-->>C: User + Roles
    C-->>F: 200 OK { token, expiresIn, user }
    F->>S: Subsequent requests (Authorization: Bearer <JWT>)
    S->>S: Validate HS256 signature, expiry & revocation list
    S->>C: Enforce @PreAuthorize role & business rules
    C->>D: Execute transaction + append audit_logs
    C-->>F: JSON Response / Standardized ApiError
    U->>F: Logout
    F->>C: POST /api/auth/logout
    C->>S: Revoke current JWT signature
    C-->>F: 200 OK
```

---

## 4. Relational Database ER Diagram (MySQL 8)

```mermaid
erDiagram
    ROLES ||--o{ USER_ROLES : grants
    USERS ||--o{ USER_ROLES : holds
    USERS ||--o{ SAMPLES : registers
    LABORATORIES ||--o{ SAMPLES : houses
    SAMPLES ||--o{ SAMPLE_ASSIGNMENTS : assigned_via
    USERS ||--o{ SAMPLE_ASSIGNMENTS : executes
    TEST_CATEGORIES ||--o{ TEST_PARAMETERS : defines
    TEST_CATEGORIES ||--o{ SAMPLE_ASSIGNMENTS : scopes
    SAMPLE_ASSIGNMENTS ||--o{ TEST_RESULTS : produces
    SAMPLES ||--o{ TEST_RESULTS : measures
    TEST_PARAMETERS ||--o{ TEST_RESULTS : validates
    USERS ||--o{ TEST_RESULTS : enters
    SAMPLE_ASSIGNMENTS ||--o{ RESULT_APPROVALS : reviewed_by
    SAMPLES ||--o{ RESULT_APPROVALS : tracks
    USERS ||--o{ RESULT_APPROVALS : decides
    SAMPLES ||--o{ GENERATED_REPORTS : reports
    RESULT_APPROVALS ||--o{ GENERATED_REPORTS : authorizes
    USERS ||--o{ GENERATED_REPORTS : generates
    USERS ||--o{ AUDIT_LOGS : triggers
    USERS ||--o{ APP_SETTINGS : updates

    ROLES {
        bigint id PK
        varchar name UK
        varchar description
    }
    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar full_name
        varchar password_hash
        varchar department
        boolean active
        datetime created_at
        datetime updated_at
    }
    LABORATORIES {
        bigint id PK
        varchar lab_code UK
        varchar name UK
        varchar location
        varchar specialty
        boolean active
    }
    SAMPLES {
        bigint id PK
        varchar sample_code UK
        varchar sample_name
        varchar sample_type
        varchar client_reference
        date received_date
        varchar priority
        varchar status
        bigint laboratory_id FK
        bigint registered_by FK
        boolean archived
    }
    SAMPLE_ASSIGNMENTS {
        bigint id PK
        bigint sample_id FK
        bigint technician_id FK
        bigint assigned_by_id FK
        bigint category_id FK
        date assigned_date
        date due_date
        varchar status
    }
    TEST_CATEGORIES {
        bigint id PK
        varchar code UK
        varchar name UK
        boolean active
    }
    TEST_PARAMETERS {
        bigint id PK
        bigint category_id FK
        varchar parameter_code UK
        varchar name
        varchar unit
        decimal reference_min
        decimal reference_max
        varchar data_type
        boolean mandatory
    }
    TEST_RESULTS {
        bigint id PK
        bigint sample_id FK
        bigint assignment_id FK
        bigint category_id FK
        bigint parameter_id FK
        bigint entered_by_id FK
        varchar measured_value
        decimal numeric_value
        varchar flag
        varchar status
    }
    RESULT_APPROVALS {
        bigint id PK
        bigint sample_id FK
        bigint assignment_id FK
        bigint reviewer_id FK
        varchar decision
        varchar rejection_reason
        varchar comments
        datetime decided_at
    }
    GENERATED_REPORTS {
        bigint id PK
        varchar report_reference UK
        bigint sample_id FK
        bigint assignment_id FK
        bigint approval_id FK
        bigint generated_by_id FK
        varchar report_status
        datetime generated_at
    }
    AUDIT_LOGS {
        bigint id PK
        bigint user_id FK
        varchar username
        varchar action
        varchar entity_name
        varchar entity_id
        text previous_value
        text updated_value
        varchar ip_address
        datetime created_at
    }
    APP_SETTINGS {
        bigint id PK
        varchar setting_key UK
        varchar setting_value
        varchar description
        bigint updated_by_id FK
    }
```

---

## 5. Key Architectural Decisions

| Decision | Choice | Rationale |
|---|---|---|
| Backend Framework | Spring Boot 3.4.2 (Java 17 bytecode target) | Long-term enterprise standard, native Bean Validation, Spring Security 6, OpenAPI 3 |
| Token Revocation | Server-side JWT blacklist keyed by token hash | Ensures `POST /api/auth/logout` genuinely invalidates active bearer tokens |
| PDF Generation | OpenPDF (`com.github.librepdf:openpdf`) | Pure Java, zero external native binaries, deterministic server-side report bytes |
| Dual DB Profile | MySQL 8.0 default + H2 MySQL-mode test profile | Real MySQL 8 in production/Docker/CI while allowing fast zero-setup local tests |
| QA Separation | Independent `qa-automation/` Maven module | Mirrors real-world SDET teams; tests the live running app purely as a black-box + DB audit |
| UI Locators | Explicit `data-testid` attributes + stable labels | Minimizes flakiness and eliminates brittle XPath expressions |
