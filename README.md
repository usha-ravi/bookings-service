# Bookings Service

Spring Boot web application for creating, managing, and approving tasks or bookings with a simple role-based workflow.

## Features

- Login/logout with Spring Security
- Dashboard with pending, approved, and rejected counts
- Task or booking creation form with title, description, date/time, priority, and assigned user
- List view with filter by status and sort by date or priority
- Approval workflow: `PENDING -> APPROVED` or `PENDING -> REJECTED`
- Manager/Admin-only approval actions
- Console-based notification simulation
- H2 in-memory database with seeded demo users and sample tasks
- CSV export for tasks
- Simple calendar view grouped by booking date
- Service-layer unit tests

## Tech Stack

- Java 17
- Spring Boot 3.4.3
- Spring MVC + Thymeleaf
- Spring Security
- Spring Data JPA
- H2 Database
- JUnit 5 + Mockito

## Project Structure

- `src/main/java/com/bookings` - application source
- `src/main/resources/templates` - Thymeleaf pages
- `src/main/resources/static` - CSS and JavaScript
- `src/test/java/com/bookings/service` - unit tests
- `WORKFLOW.md` - workflow explanation

## Setup

1. Ensure Java 17 and Maven are installed.
2. From the project root run:

```bash
mvn spring-boot:run
```

3. Open `http://localhost:8080/login`
4. Optional: open `http://localhost:8080/h2-console`

H2 settings:

- JDBC URL: `jdbc:h2:mem:bookingsdb`
- Username: `sa`
- Password: leave blank

## Demo Users

- `admin / admin123`
- `manager / manager123`
- `analyst / user123`
- `operator / user123`

## REST API

- `POST /api/tasks` - create task
- `GET /api/tasks` - list tasks with optional `status` and `sort`
- `PUT /api/tasks/{id}/approve` - approve or reject a task
- `GET /api/tasks/export` - export tasks as CSV

Example approval payload:

```json
{
  "status": "APPROVED"
}
```

## Testing

Run:

```bash
mvn test
```

