# TicketPulse

TicketPulse is a full-stack event ticketing application for concerts, festivals, and theatre. Visitors can browse events and compare standard and student ticket prices. Signed-in users can place orders and view their tickets.

## Features

- Search for events by title or venue and filter by category.
- Add tickets for multiple events to a cart and confirm an order. The backend checks availability and updates ticket inventory in PostgreSQL.
- View order history and individual ticket codes in **My Tickets**.
- Ask questions on event pages and read published answers.
- Create, edit, and archive events, update ticket inventory, and moderate questions in the admin panel.

The checkout is a demo flow and does not process payments.

## Tech stack

| Layer | Technologies |
| --- | --- |
| Frontend | React, Vite, Material UI |
| Backend | Java 21, Spring Boot, Spring Security, Spring Data JPA, JDBC |
| Database | PostgreSQL |
| Authentication | Firebase Authentication |

The [frontend](frontend/) calls the [backend](backend/) through the Vite development proxy. Spring Security validates Firebase ID tokens, and the server checks the user's Firebase UID before allowing admin actions.

## Run locally

### 1. Prepare the database

Use PostgreSQL with a database named `ticket_app` and a user named `ticket_user`, or update [application.properties](backend/src/main/resources/application.properties) for your setup. The database backup is kept separately. Restore it before running the full demo to load sample events and the tables used for orders, ticket codes, and questions.

### 2. Start the backend

Use Java 21. Set `DB_PASSWORD` in your terminal environment before starting the backend. Set `TICKETPULSE_ADMIN_UID` to enable admin access for the designated Firebase user. If you use your own Firebase project, update the frontend Firebase configuration and the backend JWT issuer and audience to match it.

```bash
cd backend
./mvnw spring-boot:run
```

The backend runs at `http://localhost:8080`. Check it at `/api/health`.

### 3. Start the frontend

From the repository root, open a second terminal:

```bash
cd frontend
npm ci
npm run dev
```

Open the URL printed by Vite, typically `http://localhost:5173`. Run `npm run build` in `frontend/` to build the app.
