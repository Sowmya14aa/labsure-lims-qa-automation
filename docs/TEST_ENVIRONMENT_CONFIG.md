# Test Environment Configuration — LabSure LIMS

| Environment | Frontend URL | Backend URL | Database | Browser |
|---|---|---|---|---|
| **Local Dev (H2)** | `http://localhost:5173` | `http://localhost:8080/api` | H2 in-memory (MySQL mode) | Chrome (headed / headless) |
| **Local Docker** | `http://localhost:3000` | `http://localhost:8080/api` | MySQL 8.0 container | Chrome / Edge / Firefox |
| **GitHub Actions CI** | `http://127.0.0.1:5173` | `http://127.0.0.1:8080/api` | MySQL 8.0 service container | Headless Chrome |
| **Production (Template)** | Configured via hosting | Configured via hosting | Managed MySQL 8.0 or demo DB | Any modern browser |

## Tool Versions Pinned
- **Java JDK:** 21 LTS (Temurin) — bytecode target Java 17
- **Spring Boot:** 3.4.2 | **OpenPDF:** 2.0.3 | **springdoc-openapi:** 2.8.4 | **jjwt:** 0.12.6
- **React:** 18.3.1 | **TypeScript:** 5.7.2 | **Vite:** 6.0.7 | **Tailwind CSS:** 3.4.17 | **Recharts:** 2.15.0
- **Selenium:** 4.27.0 | **TestNG:** 7.10.2 | **Cucumber:** 7.20.1 | **REST Assured:** 5.5.0 | **Allure:** 2.29.1
