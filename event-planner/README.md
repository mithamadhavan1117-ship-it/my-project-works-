# Event Planning Management System

Spring Boot + Thymeleaf (HTML) + MySQL web application with full CRUD operations.

## Features
- **Create** - add a new event (name, type, date, time, venue, organizer, contact, guests, budget, status, notes)
- **Read** - list all events, view one event's details, dashboard counts (Total / Planned / Confirmed / Completed)
- **Update** - edit any event
- **Delete** - delete an event (with confirmation)
- **Search** - by event name, venue or organizer
- Form validation (required fields, no negative budget/guests)

## Tech Stack
| Layer     | Technology                         |
|-----------|------------------------------------|
| Backend   | Java 17, Spring Boot 3.2, Spring MVC, Spring Data JPA |
| Frontend  | HTML, CSS, Thymeleaf               |
| Database  | MySQL 8                            |
| Build     | Maven                              |

## Requirements
- JDK 17 or above
- Maven 3.8+ (or use your IDE's built-in Maven)
- MySQL Server 8 running on port 3306

## How to Run

1. **Start MySQL.** The database `event_planner_db` is created automatically.
2. **Open** `src/main/resources/application.properties` and change the username / password to your own MySQL login:
   ```
   spring.datasource.username=root
   spring.datasource.password=root
   ```
3. **Run the project**
   ```
   mvn spring-boot:run
   ```
   (or in IntelliJ / Eclipse / STS: open as Maven project, run `EventPlannerApplication.java`)
4. **Open the browser:** http://localhost:8080

The `events` table is created automatically by Hibernate (`ddl-auto=update`).

## Project Structure
```
event-planner
├── pom.xml
└── src/main
    ├── java/com/eventplanner
    │   ├── EventPlannerApplication.java
    │   ├── model/Event.java                 (Entity)
    │   ├── repository/EventRepository.java  (Spring Data JPA)
    │   ├── service/EventService.java        (Business logic)
    │   └── controller/EventController.java  (Handles URLs)
    └── resources
        ├── application.properties           (MySQL config)
        ├── static/css/style.css
        └── templates
            ├── fragments/layout.html        (navbar, footer, head)
            └── events
                ├── list.html                (Read - all events + search)
                ├── form.html                (Create + Update)
                └── view.html                (Read - single event)
```

## URL Mapping
| URL                    | Method | Operation        |
|------------------------|--------|------------------|
| `/events`              | GET    | List / Search    |
| `/events/new`          | GET    | Create form      |
| `/events/save`         | POST   | Create / Update  |
| `/events/view/{id}`    | GET    | View details     |
| `/events/edit/{id}`    | GET    | Edit form        |
| `/events/delete/{id}`  | POST   | Delete           |

## Database Table (auto-generated)
```sql
CREATE TABLE events (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  event_type VARCHAR(50) NOT NULL,
  event_date DATE NOT NULL,
  event_time TIME NOT NULL,
  venue VARCHAR(200) NOT NULL,
  organizer VARCHAR(100) NOT NULL,
  contact_info VARCHAR(100),
  guest_count INT,
  budget DOUBLE,
  status VARCHAR(20),
  description VARCHAR(1000)
);
```
