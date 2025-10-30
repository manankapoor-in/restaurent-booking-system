# Restaurant Booking System (Spring Boot + Thymeleaf + MySQL)

## Features
- Responsive UI (Bootstrap 5), attractive icons (Font Awesome)
- Public booking: check availability → pick table → confirm
- Admin: dashboard, CRUD tables, view/cancel reservations
- Auth: form login, roles USER/ADMIN; seeded admin
- Validation: server-side (email, phone, party size)
- MySQL via JPA (Hibernate)

## Setup
1. Create MySQL db:
   ```sql
   CREATE DATABASE restaurent_db CHARACTER SET utf8mb4;
   ```
2. Update `src/main/resources/application.properties` with your credentials.
3. Run the app: `mvn spring-boot:run`.
4. Visit `http://localhost:8080`.
5. Admin login: `admin@rbs.local` / `admin123`.

## Notes
- Time slots are hourly (e.g., 19:00). Adjust defaults in `ReservationController`.
- Availability excludes inactive tables and already reserved tables for the same slot.
