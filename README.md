# Expense Tracker

Full-stack expense tracker. Spring Boot 3.5 + MySQL backend (JWT-secured REST API), React (Vite) frontend.

```
expense-tracker/
├── backend/   Spring Boot API (Java 21, Maven)
└── frontend/  React + Vite SPA
```

## Run the backend

Requires Java 21, Maven, and a running MySQL instance.

```bash
cd backend
mvn clean compile   # do this first - see verification notes below
mvn spring-boot:run
```

Defaults (override via env vars if needed): MySQL at `localhost:3306`, user `root`/`root`, schema `expense_tracker_db` (auto-created). Server runs on `:8080`. Swagger UI: `http://localhost:8080/swagger-ui.html`.

Env vars you may want to set: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `SERVER_PORT`, `CORS_ALLOWED_ORIGINS`.

A smoke-test script is included: `./backend/test-api.sh` (run it once the app is up — exercises register → login → CRUD → search → summaries → delete end to end).

## Run the frontend

Requires Node.js.

```bash
cd frontend
npm install
npm run dev
```

Opens on `http://localhost:5173`. It expects the backend at `http://localhost:8080/api` by default — change `VITE_API_BASE_URL` in `frontend/.env` if yours differs.

## Verification notes (read this before reporting a bug as "my setup is wrong")

- **Frontend**: actually built and run in the sandbox that produced this project — `npm install`, `npm run build` (production bundle, zero errors), and the dev server were all executed for real. Import resolution was also cross-checked programmatically. I'm confident this half works as shipped.
- **Backend**: could **not** be compiled or run in that same sandbox — Maven Central is blocked there, so there's no way to actually invoke `mvn compile`. Two real bugs were found and fixed through static review and a real compile-error report:
  1. An earlier edit had nested `spring.jpa.*` under `jwt` instead of `spring` in `application-prod.yml` (caught by parsing the YAML's actual structure, not just checking it for valid syntax).
  2. `SecurityConfig.java` imported `UsernamePasswordAuthenticationFilter` from the wrong package (`org.springframework.security.authentication` instead of `org.springframework.security.web.authentication`), and Lombok's annotation processor wasn't being picked up reliably, which is why getters/setters/builders appeared "missing" across many unrelated classes even though every class's annotations were individually correct. Fixed by correcting the import and explicitly wiring Lombok into `maven-compiler-plugin`'s `annotationProcessorPaths` in `pom.xml`, with the version pinned explicitly (`1.18.36`) rather than left ambiguous.
  
  **Please run `mvn clean compile` yourself as the next step** — particularly to confirm the `jjwt:0.12.6` API calls in `JwtService` match what actually resolves from Maven Central on your machine, since that's the one area I still can't verify directly.

## Feature checklist

- [x] User registration / login (BCrypt + JWT)
- [x] JWT-protected API — `userId` is derived from the verified token, never from client input
- [x] Add / update / delete / view expenses
- [x] Search expenses, filter by category and date range
- [x] Category-wise breakdown
- [x] Monthly summary
- [x] Dashboard endpoint (all-time total, this-month total, category breakdown, recent expenses)
- [x] Jakarta validation + global exception handling with consistent error shape
- [x] React frontend: login, register, dashboard, expense list with filters, add/edit form, responsive layout
