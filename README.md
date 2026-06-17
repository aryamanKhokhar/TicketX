# TicketX

TicketX is a high-performance, concurrent event ticketing backend system engineered with Spring Boot 3.x and Java 21. The platform is architected to eliminate double-booking anomalies, manage real-time inventory, and streamline secure booking workflows under high traffic density.

## Key Architecture & Core Features

* **Advanced Concurrency Handling:** Implements a layered concurrency model combining **Redis-based distributed locking** for multi-node deployments with **JPA Optimistic & Pessimistic locking** to enforce strict data atomicity and eliminate race conditions during peak reservation spikes.
* **Asynchronous Inventory Recycling:** Features an automated background scheduler that monitors temporary seat reservation holds, instantly releasing and recycling expired holds to maximize ticketing inventory availability.
* **Enterprise Security Architecture:** Outfitted with stateless **Spring Security** integrated with **JWT (JSON Web Tokens)** to handle authentication and strict Role-Based Access Control (RBAC) across public and administrative endpoints.
* **Scalable Data Layer:** Utilizes **PostgreSQL** coupled with **Spring Data JPA** for transactional safety, backed by **Redis** as a distributed caching and synchronization layer.

---

## Technology Stack

* **Core Framework:** Java 21, Spring Boot 3.x, Spring Data JPA
* **Security:** Spring Security, JWT (JSON Web Tokens)
* **Data & Caching:** PostgreSQL, Redis
* **Build & Ecosystem:** Maven, RESTful API design

---

## System Requirements & Prerequisites

* Java 21 or later
* Apache Maven 3.x
* PostgreSQL Database Engine
* Redis Server Instance

---

## Core API Endpoints

### 🗓️ Event Infrastructure
* `GET    /api/events` — Retrieve all active events
* `GET    /api/events/{id}` — Fetch specific event metadata
* `POST   /api/events` — Initialize a new event configuration (Admin)
* `PUT    /api/events/{id}` — Modify event capacity/pricing (Admin)
* `DELETE /api/events/{id}` — Deprecate an event (Admin)

### 🪑 Inventory & Seat Mapping
* `GET    /api/events/{eventId}/seats` — Check real-time seat availability
* `GET    /api/events/{eventId}/seats/{category}` — Filter availability by tier (VIP, General, Balcony)

### 🔒 Operational Transactions
* `POST   /api/reservations` — Secure a temporary seat hold (Trigger locks & expiration scheduler)
* `DELETE /api/reservations/{id}` — Explicit hold cancellation
* `POST   /api/bookings` — Convert active reservation holds into finalized, secure transactions
* `DELETE /api/bookings/{id}` — Process secure cancellations and trigger asset rollback

---