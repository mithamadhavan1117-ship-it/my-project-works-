# BEAUTY ZONE - Bridal & Beauty Service Booking Platform

Java 21 - Spring Boot 3.3 - Maven - Spring MVC - Spring Data JPA - Spring Security - MySQL - Thymeleaf - Bootstrap 5

## 1. Prerequisites
- JDK 21, Maven 3.9+ (or the Maven bundled with Spring Tool Suite)
- MySQL 8 running on localhost:3306
- Internet access in the browser (Bootstrap, icons and Google Fonts load from CDNs)

## 2. Database
Nothing to create by hand: the JDBC URL contains `createDatabaseIfNotExist=true`, Hibernate creates all
tables (`users, roles, user_roles, services, appointment_slots, bookings, payments`), and on first start the app
seeds roles, the two demo accounts, the 10 services and 21 days of appointment slots.

Edit `src/main/resources/application.properties` and set your MySQL username and password:

    spring.datasource.username=root
    spring.datasource.password=root

Optional: `database/beautyzone_schema.sql` holds the same schema plus sample data if you want to create it manually.

## 3. Import into Spring Tool Suite / Eclipse
1. File > Import > Maven > Existing Maven Projects.
2. Browse to the `beauty-zone` folder (the one containing `pom.xml`), Finish.
3. Wait for Maven to download dependencies. Right-click the project > Maven > Update Project (Alt+F5) if needed.
4. Project > Properties > Java Compiler: compliance level 21. Window > Preferences > Java > Installed JREs: JDK 21.

## 4. Run
- STS/Eclipse: right-click `BeautyZoneApplication.java` > Run As > Spring Boot App (or Java Application).
- Command line: `mvn spring-boot:run`  or  `mvn clean package && java -jar target/beauty-zone-1.0.0.jar`
- Open http://localhost:8080

## 5. Logins
| Role     | Email                    | Password     |
|----------|--------------------------|--------------|
| Admin    | admin@beautyzone.com     | Admin@123    |
| Customer | customer@beautyzone.com  | Customer@123 |

New customers can register at /register. Change the demo passwords before any real use.

## 6. Where things are
    src/main/java/com/beautyzone
      BeautyZoneApplication.java
      config/       SecurityConfig, WebConfig (serves /uploads), DataInitializer (seed data)
      entity/       User, Role, ServiceItem, AppointmentSlot, Booking, Payment + enums
      repository/   Spring Data JPA repositories
      service/      business rules (BookingService prevents double booking), reports, file storage
      controller/   public, auth, customer, admin controllers + REST ApiController
      dto/          form objects and dashboard/report objects
      exception/    BusinessException
    src/main/resources
      application.properties
      templates/    Thymeleaf pages (fragments/, customer/, admin/)
      static/css, static/js, static/images

## 7. How the main features work
- Double-booking protection: BookingService locks the slot row (PESSIMISTIC_WRITE) inside one transaction, checks it is
  free, then marks it booked. The slot has a unique (date, start time) constraint and a version column as well.
  Cancel/reject releases the slot.
- Live availability: the booking page calls GET /api/slots/available?date=YYYY-MM-DD every 10 seconds.
- Dashboard numbers refresh from GET /api/admin/stats every 15 seconds.
- Admin: services (with image upload), customers, bookings (approve / reject / status / reschedule / create / delete),
  availability slots (single + bulk generate), payments, and a date-range booking report with CSV export.
- Customer: register, browse/search/filter, book, change time, cancel, history, confirmation page, profile + password.

## 8. REST endpoints
Public: GET /api/services, /api/services/{id}, /api/slots/available?date=
Customer: GET /api/my/bookings      Admin: GET /api/admin/stats

## 9. Notes
- Service images are generated vector illustrations. Replace them from Admin > Services > Edit > Image
  (uploads are stored in the `uploads/` folder next to where you run the app).
- Appointment slots are shared across services (one booking per slot); service duration is shown to customers
  but slot length is set by the admin.
- Payments are recorded by the admin (cash/UPI/card/bank transfer); there is no online payment gateway.
