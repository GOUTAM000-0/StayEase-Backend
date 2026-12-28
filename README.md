# hotel-booking-backend
# StayEase – Hotel Booking System (Backend)

A full-stack hotel booking platform backend built using Java, Spring Boot, Spring Security, JWT and MySQL.

## Tech Stack

- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA / Hibernate
- MySQL
- Maven
- Postman

## Features Implemented

- User registration and authentication
- JWT-based authentication and authorization
- Role-based access control (Admin, Hotel Owner, Customer)
- Hotel owner registration
- Hotel registration and admin approval workflow
- Hotel management APIs
- Room category management
- City-based hotel search
- Approved hotel filtering

## Project Structure

```text
src/main/java/com/hotelbooking/
├── config/
├── controller/
├── dto/
├── entity/
└── repository/
```

## Database Configuration

Configure these environment variables before running the application:

- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`

Database name: `hotel_booking_db`

## Running the Backend

Clone the repository:

```bash
git clone https://github.com/GOUTAM000-0/StayEase-Backend.git
cd StayEase-Backend
```

Run the application:

```bash
./mvnw spring-boot:run
```

Backend URL: `http://localhost:8080`

## API Base URL

`http://localhost:8080/api`

## Project Status

Backend development is in progress. Booking management, availability checking and database locking are planned for upcoming development phases.
