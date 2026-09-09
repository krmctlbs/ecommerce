# E-Commerce Microservices Project

This is the final capstone project for my software engineering internship. It's a Direct-to-Consumer (D2C) e-commerce backend built with Java and Spring Boot, using a microservices architecture. 

The goal was to build a scalable system where each service handles its own domain and connects to its own database, avoiding the tight coupling of a monolith.

## Architecture

The system consists of 4 main services running behind an API Gateway:

*   **API Gateway (Port 8080):** The main entry point for all frontend requests. It routes traffic and checks JWT tokens.
*   **Auth Service (Port 8083):** Handles registration and login. Passwords are encrypted with BCrypt, and it generates JWTs for logged-in users.
*   **Product Service (Port 8081):** Manages the product catalog, brands, categories, inventory, and reviews. Uses Redis to cache frequently viewed products.
*   **Order Service (Port 8082):** Manages shopping carts and the checkout flow. Carts are kept in Redis so we don't clutter the main database. During checkout, it securely calls the Product Service via `RestClient` to deduct inventory.

## Tech Stack

*   **Core:** Java 25, Spring Boot 4.1.0
*   **Databases:** PostgreSQL (Database-per-service), Redis (Cart & Cache)
*   **Security:** Spring Security, JWT, BCrypt
*   **Communication:** Spring RestClient (Synchronous)
*   **Testing:** JUnit 5, Mockito
*   **Tools:** Docker, Maven, Swagger UI

## Running Locally

1. Create a `.env` file in the root directory and add your secrets (use `.env.example` as a template).
2. Start the database containers:
   ```bash
   docker-compose up -d
   ```
3. Run the microservices from your IDE or terminal.
4. Test the endpoints using Postman or access the Swagger UI on the individual service ports (e.g., `http://localhost:8081/swagger-ui.html`).
