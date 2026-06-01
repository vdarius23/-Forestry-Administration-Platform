# Forestry Administration Web App

Full-stack MVP for a Romanian forestry administration platform covering:

- contractor cutting requests
- Ocol Silvic review and marking workflows
- authority dashboards and county-filtered anomaly alerts

## Final Application

This repository now runs as one final cumulative application: a single HTTPS Spring Boot server that serves the frontend and API together while also keeping the persisted workspaces, secure 3-step authentication, role permissions, admin tools, chat, offline request sync, and live simulation features in the same runtime.

```powershell
cd C:\Users\magnu\OneDrive\Desktop\MPP
.\start-final-app.ps1
```

Open the app on the client machine with:

- `https://DESKTOP-90KG34V:8443`
- or `https://<server-lan-ip>:8443` if the hostname is not reachable on the LAN

For a same-machine smoke test, use:

- `https://127.0.0.1:8443`

The bundled local certificate covers `DESKTOP-90KG34V`, `localhost`, and `127.0.0.1`. If you open the app through a raw LAN IP, the traffic is still encrypted, but the browser may show a local certificate warning until that certificate is trusted on the client machine.

## Render deployment

The repository now includes a full Render deployment setup for the cumulative final app:

- [render.yaml](C:/Users/magnu/OneDrive/Desktop/MPP/render.yaml) provisions:
  - one public web service
  - one managed Postgres database
  - one Redis-compatible Key Value instance
- [Dockerfile](C:/Users/magnu/OneDrive/Desktop/MPP/Dockerfile) builds the React frontend, copies it into Spring Boot static assets, packages the backend, and runs one containerized final app
- [application-render.properties](C:/Users/magnu/OneDrive/Desktop/MPP/backend/src/main/resources/application-render.properties) disables the local keystore because Render terminates TLS for you
- [render-start.sh](C:/Users/magnu/OneDrive/Desktop/MPP/scripts/render-start.sh) converts Render's Postgres connection string into the JDBC URL Spring Boot expects

To deploy on Render:

1. Put this folder in a GitHub repository.
2. In Render, create a new Blueprint and point it to that repository.
3. Render will detect [render.yaml](C:/Users/magnu/OneDrive/Desktop/MPP/render.yaml) and provision the full stack.
4. After the first deploy finishes, open the generated `onrender.com` URL.

Important notes for Render:

- The app should run with `SPRING_PROFILES_ACTIVE=final,render`, which is already configured in the Blueprint.
- Render provides HTTPS at the edge, so the app itself runs plain HTTP inside the container.
- The Blueprint is currently configured with free plans to keep setup simple. Free services may cold-start, so for a live presentation a paid web service plan is safer.

What this final mode demonstrates for the lab:

- HTTPS-encrypted frontend and backend communication
- secure register, login, logout, and password recovery flows
- three-step authentication using password, one-time code, and security phrase
- JWT tokens that carry role and permission claims
- inactivity-based session expiration
- role-aware authorization for `CONTRACTOR`, `OCOL`, and `AUTHORITY`
- PostgreSQL-backed forests, requests, marking visits, exploitation lots, alerts, and authority administration
- global real-time chat with WebSockets and Redis-backed persistence when Redis is available
- offline request fallback, reconnect synchronization, and the fake request generator from the silver workflow

### Demo accounts

- Contractor: `contractor@forestapp.ro` / `Password123!` / `pine-ridge-echo`
- Ocol: `ocol@forestapp.ro` / `Password123!` / `district-cedar-watch`
- Authority: `authority@forestapp.ro` / `Password123!` / `oversight-fir-signal`

### Invite codes

- Contractor: `FOREST-CONTRACTOR-2026`
- Ocol: `FOREST-OCOL-2026`
- Authority: `FOREST-AUTHORITY-2026`

### Validation commands

Backend auth and session coverage:

```powershell
cd C:\Users\magnu\OneDrive\Desktop\MPP\backend
mvn test
```

Frontend login/register/recovery coverage:

```powershell
cd C:\Users\magnu\OneDrive\Desktop\MPP\frontend
npm run test
```

HTTPS browser smoke for the final flow:

```powershell
cd C:\Users\magnu\OneDrive\Desktop\MPP\frontend
npm run test:e2e
```

### What this final version includes

- HTTPS-encrypted frontend and backend communication
- secure register, login, logout, and password recovery flows
- three-step authentication using password, one-time code, and security phrase
- JWT tokens with role and permission claims
- inactivity-based secure session expiration
- PostgreSQL-backed forests, requests, marking visits, exploitation lots, alerts, and admin data
- global real-time chat with Redis-backed persistence when Redis is available
- offline request fallback, reconnect synchronization, and live fake-request generation

### Routes to present

- `/login`
- `/dashboard/contractor`
- `/dashboard/ocol`
- `/dashboard/authority`
- `/requests`
- `/review-requests`
- `/chat`
- `/admin/users`
- `/admin/data`

### Relational model summary

- `app_user` stores only user facts (`name`, `email`, `password`, workspace `role`) and references access control through the join table `user_access_role`.
- `access_role` and `app_permission` normalize security metadata into separate tables, with `access_role_permission` removing repeated permission strings from user rows.
- `forest` stores forest facts and references owner and responsible Ocol by foreign key instead of duplicating user details.
- `stand` depends only on its own primary key and the referenced `forest_id`, so stand facts are not duplicated across forests.
- `cutting_request`, `marking_visit`, `exploitation_lot`, `alert`, and `alert_settings` each keep only attributes that belong to that entity and link to related entities by foreign key.
- Because descriptive attributes are separated from relationship tables and no non-key column depends on another non-key column in the same table, the schema is normalized to third normal form.

## Stack

- Frontend: React, React Router, Bootstrap, React-Bootstrap, Axios, Leaflet, Recharts, Vite
- Backend: Spring Boot 2.7, Spring Web, Spring Security, Spring Data JPA, JWT, Lombok
- Database: PostgreSQL

Spring Boot 2.7 was used so the backend remains compatible with Java 8 environments.

## Project structure

```text
backend/    Spring Boot API
frontend/   React app
database/   PostgreSQL schema and seed scripts
```

## Demo users

- Contractor: `contractor@forestapp.ro` / `Password123!`
- Ocol: `ocol@forestapp.ro` / `Password123!`
- Authority: `authority@forestapp.ro` / `Password123!`

## Backend setup

1. Install Java 8+ and Maven 3.9+.
2. Create a PostgreSQL database named `forestry_admin`, or use the portable local PostgreSQL helper already wired into the launcher.
3. Copy `backend/.env.example` to your environment or export the variables manually if you need custom database credentials.
4. Optionally run `database/schema.sql` and `database/seed.sql` yourself.
5. Or let the application create/update tables and seed demo data through `DataInitializer`.
6. Run the final HTTPS backend with either:

```powershell
cd C:\Users\magnu\OneDrive\Desktop\MPP
.\start-final-app.ps1 -BackendOnly
```

or:

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=final"
```

The final backend starts on `https://127.0.0.1:8443` by default.

## Frontend setup

1. Install Node.js 16+.
2. Copy `frontend/.env.example` to `.env` if you need a custom API base URL.
3. Run:

```bash
cd frontend
npm install
npm run dev
```

The frontend starts on `http://localhost:5173`.

## Main routes

### Contractor

- `/dashboard/contractor`
- `/forests`
- `/forests/:id`
- `/requests`
- `/requests/new`
- `/requests/:id`
- `/requests/:id/edit`
- `/marking`
- `/exploitation`
- `/sumal`
- `/statistics`

### Ocol Silvic

- `/dashboard/ocol`
- `/review-requests`
- `/marking-scheduler`
- `/exploitation-monitoring`
- `/sumal-verification`
- `/statistics`

### Authority

- `/dashboard/authority`
- `/alerts`
- `/alerts/settings`
- `/inspections`
- `/statistics`

## Key backend endpoints

- `POST /api/auth/login`
- `GET /api/forests`
- `GET /api/forests/{id}`
- `POST /api/forests`
- `GET /api/requests`
- `GET /api/requests/{id}`
- `POST /api/requests`
- `PUT /api/requests/{id}`
- `DELETE /api/requests/{id}`
- `PUT /api/requests/{id}/review`
- `PUT /api/requests/{id}/approve`
- `PUT /api/requests/{id}/reject`
- `POST /api/marking-visits`
- `GET /api/marking-visits`
- `GET /api/exploitation-lots`
- `GET /api/alerts`
- `GET /api/alerts/settings`
- `PUT /api/alerts/settings`
- `GET /api/dashboard/contractor`
- `GET /api/dashboard/ocol`
- `GET /api/dashboard/authority`

## Notes

- Satellite alerts are informative only and do not automatically imply illegal cutting.
- SUMAL and live satellite ingestion are intentionally left as placeholders in this MVP.
- Demo data is available both as SQL scripts and as Spring Boot startup seeding in `DataInitializer`.
