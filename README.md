# 🎓 Student Management System API

A robust, production-ready RESTful API for managing students, courses, and user roles. Built with **Java 17** and **Spring Boot**, this backend system implements industry best practices including **JWT Authentication**, **Role-Based Access Control (RBAC)**, **Redis Caching**, and **Docker Containerization**.

## 🚀 Key Features

*   **Secure Authentication:** JSON Web Token (JWT) based login and registration system.
*   **Role-Based Access Control (RBAC):** Distinct permissions for `ADMIN`, `TEACHER`, and `STUDENT` roles.
    *   *Admins* have full access to manage students and teachers.
    *   *Teachers* can view and update student records.
    *   *Students* can only access their specific data and enrolled courses.
*   **High Performance:** Integrated **Redis** for distributed caching to drastically reduce database load on frequently accessed endpoints.
*   **Persistent Storage:** Uses **PostgreSQL** for reliable relational data storage.
*   **Interactive API Documentation:** Automatically generated **Swagger UI (OpenAPI 3)** for seamless endpoint testing by developers.
*   **Cloud Ready:** Fully containerized with a highly optimized multi-stage **Dockerfile** ensuring out-of-the-box deployment to platforms like Render, AWS, or Railway.

## 🏗️ Architecture Stack

*   **Core Framework:** Spring Boot (Java 17)
*   **Security:** Spring Security & `io.jsonwebtoken` (JWT)
*   **Database:** PostgreSQL (Spring Data JPA / Hibernate)
*   **Caching Layer:** Redis (Spring Boot Cache)
*   **API Specs:** Springdoc OpenAPI (Swagger UI)
*   **Build Tool:** Maven
*   **Containerization:** Docker & Docker Compose

## 🛠️ Local Development Setup

### 1. Prerequisites
*   Docker & Docker Desktop (Recommended)
*   Java 17 & Maven (If running manually without Docker)

### 2. Environment Variables
Create a `.env` file in the root directory mapping the required credentials:
```env
DB_PASSWORD=your_postgres_password
ADMIN_USERNAME=Admin
ADMIN_PASSWORD=secure_admin_password
JWT_SECRET=your_base64_encoded_jwt_secret_key_here
```

### 3. Running with Docker (Easiest Way)
The project includes a `docker-compose.yml` file that will automatically spin up the Spring Boot Application, a PostgreSQL database, and a Redis container.

```bash
docker-compose up -d --build
```

*The application will be accessible at `http://localhost:8080`.*

### 4. Running Manually
If you prefer not to use Docker for the application runtime, ensure PostgreSQL and Redis are running locally on their default ports (5432 and 6379), and run:

```bash
./mvnw spring-boot:run
```

## 📚 API Documentation

Once the application is running, you can access the interactive Swagger UI dashboard to explore and test all available endpoints:

👉 **[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)**

*(Note: To test secured endpoints in Swagger, login via the `/auth/login` endpoint to receive a JWT token, and paste it into the "Authorize" button at the top of the Swagger page.)*

## 🌩️ Cloud Deployment (Render)

This project is configured specifically to run perfectly on constrained cloud environments like Render's Free Tier:
1. Look at the `Dockerfile` `ENTRYPOINT`. The JVM is intentionally restricted (`-Xmx300m`) to prevent Out-Of-Memory (OOM) kills on a 512MB RAM constraint.
2. The application dynamically binds to the `$PORT` environment variable injected by Render (`--server.port=${PORT:-8080}`).
3. Simply create a **Web Service** on Render pointing to your GitHub repository, and provide the PostgreSQL and Redis Internal Connection URLs in the Environment Variables tab.
