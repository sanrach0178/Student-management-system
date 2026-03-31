# 🎓 Student Management System API

A robust, production-ready RESTful API for managing students, courses, and user roles. Built with **Java 17** and **Spring Boot**, this backend system implements industry best practices including **JWT Authentication**, **Role-Based Access Control (RBAC)**, **Redis Caching**, and **Docker Containerization**.

---

## 🚀 Key Features

*   **Secure Authentication:** JSON Web Token (JWT) based login and registration system.
*   **Role-Based Access Control (RBAC):** Distinct permissions for `ADMIN`, `TEACHER`, and `STUDENT` roles.
    *   **Admins**: Full access to manage students and teachers across the system.
    *   **Teachers**: Granular permissions to view and update student records.
    *   **Students**: Restricted access, allowing view-only access to their specific profile and enrolled courses.
*   **High Performance & Low Latency:** Integrated **Redis** for distributed caching to drastically reduce database load on frequently accessed endpoints (e.g., retrieving student list or specific profiles).
*   **Persistent Storage:** Uses **PostgreSQL** for reliable relational data storage with Spring Data JPA entity mappings.
*   **Interactive API Documentation:** Automatically generated **Swagger UI (OpenAPI 3)** for seamless endpoint testing by developers.
*   **Cloud Ready:** Fully containerized with a highly optimized multi-stage **Dockerfile** ensuring out-of-the-box deployment to platforms like Render, AWS, or Railway.
*   **Centralized Error Handling:** Global exception handling returning standardized error responses for a consistent developer experience.

## 🏗️ System Architecture

This project follows a standard **N-Tier (Layered) Architecture**, ensuring strict separation of concerns, maintainability, and scalability.

### 1. Presentation Node / Controller Layer
*   Interacts directly with the HTTP requests (`/api/v1/...`).
*   Responsible for input validation (using `@Valid` and Bean Validation) to ensure incoming DTOs are correctly structured before they hit business logic.
*   Delegates heavy processing to the Service layer and returns standardized `ResponseEntity` objects (JSON).

### 2. Business Logic / Service Layer
*   Contains the core business rules of the application (e.g., validating role assignments, checking course capacity).
*   **Integration with Redis Cache**: Methods are annotated with `@Cacheable`, `@CachePut`, and `@CacheEvict` to intercept database reads, significantly lowering database overhead on repetitive entity fetching.
*   Maps standard JPA Entities to Response DTOs to avoid leaking entire database models to the client.

### 3. Data Access / Repository Layer
*   Extends Spring Data JPA interfaces (`JpaRepository`), providing out-of-the-box CRUD operations on PostgreSQL.
*   Contains custom derived queries and native queries tailored for more complex relational joins.

### 4. Security & Authentication Architecture
*   **Filters:** Utilizes `OncePerRequestFilter` to intercept every incoming HTTP request.
*   **JWT Validation:** Checks the Authorization Header for a valid Bearer Token. It decodes the JWT to extract the `username` and assigned `GrantedAuthorities` (roles).
*   **Security Context:** Populates the `SecurityContextHolder`, which Spring Security uses at the Endpoint level (`@PreAuthorize("hasRole('ADMIN')")`) to allow or deny access natively.

### 5. Entity Relationship (Domain Model)
*   **User Entity:** Core authentication model handles credentials and Roles.
*   **Student Entity:** Contains primary profile data.
*   **Course Entity:** Contains class configuration and data.
    *(Relationships are mapped using `@OneToMany`, `@ManyToOne`, etc., and are managed by Hibernate).*

## 🛠️ Technology Stack

*   **Core Framework:** Spring Boot 3.x (Java 17)
*   **Security & Auth:** Spring Security & `io.jsonwebtoken` (JWT parser/builder)
*   **Database:** PostgreSQL (Relational) via Spring Data JPA / Hibernate
*   **Caching Layer:** Redis (In-Memory Data Store) via Spring Boot Cache
*   **API Specs:** Springdoc OpenAPI (Swagger UI)
*   **Build Tool:** Maven
*   **Containerization:** Docker & Docker Compose

---

## 💻 Local Development Setup

### 1. Prerequisites
*   Docker & Docker Desktop (Recommended for the easiest path)
*   Java 17 & Maven (If running manually without Docker)

### 2. Environment Variables
Create a `.env` file in the root directory mapping the required credentials:
```env
DB_PASSWORD=your_postgres_password
ADMIN_USERNAME=Admin
ADMIN_PASSWORD=secure_admin_password
JWT_SECRET=your_base64_encoded_jwt_secret_key_here
```
*(Hint: Generate a strong, Base64-encoded secret for `JWT_SECRET` prior to launch).*

### 3. Running with Docker (Easiest Way)
The project includes a `docker-compose.yml` file that will automatically spin up the Spring Boot Application, a PostgreSQL database server, and a Redis container all configured together.

```bash
docker-compose up -d --build
```
*The application will boot and become accessible at `http://localhost:8080`.*

### 4. Running Manually
If you prefer not to use Docker for the application runtime, ensure a PostgreSQL instance (port 5432) and a Redis instance (port 6379) are running locally, then execute:

```bash
./mvnw spring-boot:run
```

---

## 📚 API Documentation (Swagger)

Once the application is running, you can access the interactive Swagger UI dashboard to explore, test, and view schemas for all available endpoints:

👉 **[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)**

**Testing Secured Endpoints:**
1. Navigate to the `/auth/login` endpoint in Swagger.
2. Supply valid credentials (e.g., your Admin credentials).
3. Copy the returned JWT token.
4. Click the **"Authorize"** button (Padlock icon) at the top of the Swagger page.
5. Paste the token as `Bearer <your_token>` and click Authorize. Subsequent requests will include your token header.

---

## 🌩️ Cloud Deployment (Render / Heroku)

This project is explicitly configured to run reliably on resource-constrained cloud environments (e.g., Render's Free Tier):
1. **Memory Optimization:** Look at the `Dockerfile` `ENTRYPOINT`. The JVM is intentionally restricted (`-Xmx300m`) to prevent Out-Of-Memory (OOM) kills on a 512MB RAM constraint.
2. **Dynamic Port Binding:** The application dynamically binds to the `$PORT` environment variable injected by Render/Heroku (`--server.port=${PORT:-8080}`).
3. **Deployment Steps:** Simply create a **Web Service** on Render, point it to your GitHub repository, and provide your `DATABASE_URL` (PostgreSQL) and `REDIS_URL` via the Environment Variables tab. The Dockerfile handles the rest!
