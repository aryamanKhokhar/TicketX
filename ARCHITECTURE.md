# Ticketmaster Clone Architecture

This document explains the key architectural patterns and behaviors implemented in the Ticketmaster Clone application.

## Concurrency Control Patterns

### 1. Pessimistic Locking

```mermaid
sequenceDiagram
    participant Client
    participant Service
    participant Repository
    participant Database

    Client->>Service: Request Seat Reservation
    Service->>Repository: findByIdWithLock(seatId)
    Repository->>Database: SELECT FOR UPDATE
    Database-->>Repository: Locked Seat
    Repository-->>Service: Seat Entity
    Service->>Service: Validate Availability
    Service->>Repository: Save Reservation
    Repository->>Database: UPDATE
    Database-->>Repository: Confirmation
    Repository-->>Service: Updated Entity
    Service-->>Client: Reservation Confirmed
```

**Purpose**: Prevents double-booking of seats by acquiring a database-level lock before processing the reservation.

### 2. Optimistic Locking

```mermaid
sequenceDiagram
    participant Client1
    participant Client2
    participant Service
    participant Database

    Client1->>Service: Update Event
    Service->>Database: Read Event (version=1)
    Client2->>Service: Update Same Event
    Service->>Database: Read Event (version=1)
    Client1->>Service: Save Changes
    Service->>Database: UPDATE (version=1)
    Database-->>Service: Success
    Client2->>Service: Save Changes
    Service->>Database: UPDATE (version=1)
    Database-->>Service: OptimisticLockingFailureException
    Service-->>Client2: Error: Concurrent Modification
```

**Purpose**: Handles concurrent updates to events and bookings by using version numbers to detect conflicts.

### 3. Distributed Locking with Redis

```mermaid
sequenceDiagram
    participant Client1
    participant Client2
    participant Service1
    participant Service2
    participant Redis
    participant Database

    Client1->>Service1: Reserve Seat
    Service1->>Redis: SET seat_lock:123
    Redis-->>Service1: Success
    Service1->>Database: Process Reservation
    Client2->>Service2: Reserve Same Seat
    Service2->>Redis: SET seat_lock:123
    Redis-->>Service2: Failure
    Service2-->>Client2: Seat Already Reserved
    Service1->>Database: Complete Reservation
    Service1->>Redis: DEL seat_lock:123
```

**Purpose**: Provides distributed locking across multiple application instances using Redis.

## Reservation Flow

```mermaid
stateDiagram-v2
    [*] --> Available
    Available --> Reserved: User Initiates Reservation
    Reserved --> Available: Reservation Expires
    Reserved --> Booked: User Confirms Booking
    Reserved --> Available: User Cancels
    Booked --> [*]: Final State
```

## Data Model Relationships

```mermaid
erDiagram
    EVENT ||--o{ SEAT : has
    SEAT ||--o| RESERVATION : has
    RESERVATION ||--o| BOOKING : has
    USER ||--o{ RESERVATION : makes
    EVENT {
        long id PK
        string name
        datetime eventDateTime
        int totalCapacity
        decimal price
        long version
    }
    SEAT {
        long id PK
        string seatNumber
        enum category
        boolean available
        long version
    }
    RESERVATION {
        long id PK
        datetime reservationTime
        datetime expirationTime
        boolean isActive
        long version
    }
    BOOKING {
        long id PK
        decimal totalAmount
        datetime bookingTime
        enum status
        long version
    }
    USER {
        long id PK
        string email
        string password
    }
```

## Key Behaviors and Their Purposes

1. **Pessimistic Locking**

   - **Purpose**: Prevents double-booking of seats
   - **Implementation**: Uses `@Lock(LockModeType.PESSIMISTIC_WRITE)` in repositories
   - **Use Cases**: Seat reservations, booking confirmations

2. **Optimistic Locking**

   - **Purpose**: Handles concurrent updates to shared resources
   - **Implementation**: Uses `@Version` field in entities
   - **Use Cases**: Event updates, booking modifications

3. **Distributed Locking**

   - **Purpose**: Coordinates actions across multiple application instances
   - **Implementation**: Redis-based locking with timeouts
   - **Use Cases**: Seat reservations in distributed environment

4. **Reservation Timeout**

   - **Purpose**: Prevents indefinite seat holds
   - **Implementation**: Redis TTL and scheduled cleanup
   - **Use Cases**: Temporary seat reservations

5. **Transaction Management**

   - **Purpose**: Ensures data consistency
   - **Implementation**: `@Transactional` annotations
   - **Use Cases**: All critical operations

6. **Version Control**

   - **Purpose**: Tracks entity modifications
   - **Implementation**: `@Version` field in entities
   - **Use Cases**: All entities requiring concurrent access

7. **Scheduled Cleanup**
   - **Purpose**: Maintains system cleanliness
   - **Implementation**: `@Scheduled` tasks
   - **Use Cases**: Expired reservation cleanup

## Security Patterns

1. **JWT Authentication**

   - **Purpose**: Secure user authentication
   - **Implementation**: JWT tokens with expiration
   - **Use Cases**: API access control

2. **Password Encryption**

   - **Purpose**: Secure password storage
   - **Implementation**: BCrypt encryption
   - **Use Cases**: User password management

3. **Role-Based Access**
   - **Purpose**: Control user permissions
   - **Implementation**: Spring Security roles
   - **Use Cases**: API endpoint access
