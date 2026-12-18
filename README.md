# TicketPulse

Event ticketing web app for concerts, festivals and theatre.
Web Design and Programming course project.

## Features
- Firebase login and sign up, with a separate admin role
- Browse events by category and search
- Cart with Standard and Student tickets
- My Tickets page: purchase history with dates and ticket codes
- Ask questions about events, admin answers them
- Admin Panel: Messages, Update Stock, Manage Events

## Technologies
- Frontend: React, Material UI, JavaScript, Vite
- Backend: Java, Spring Boot (Controller, Service, Repository, Entity, DTO, Security, Exception Handling)
- Database: PostgreSQL

## Folder structure
- TicketPulse-Report.pdf: project report
- SourceCode/frontend: React app
- SourceCode/backend: Spring Boot app
- SourceCode/database: PostgreSQL dump (ticket_app_backup.dump)

## How to run
1. Restore the database:
   pg_restore -U ticket_user -h localhost -d ticket_app SourceCode/database/ticket_app_backup.dump
2. Backend: set DB_PASSWORD and TICKETPULSE_ADMIN_UID, then
   cd SourceCode/backend && ./mvnw spring-boot:run
3. Frontend:
   cd SourceCode/frontend && npm install && npm run dev
