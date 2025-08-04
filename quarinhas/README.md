# Quarinhas - Rinha de Backend 2025 Solution

This project is a solution for the Rinha de Backend 2025 challenge, implementing a payment intermediation system that routes payment requests to either a default or fallback payment processor to maximize profit.

## Architecture Overview

The solution uses a reactive architecture built with Quarkus, featuring:

- **Load Balancing**: Nginx for distributing traffic across application instances
- **Application Instances**: Two Quarkus reactive applications handling payment processing
- **Database**: PostgreSQL for persistent storage of payment records
- **Caching**: Redis for caching processor health status and other data
- **Circuit Breaker Pattern**: To handle payment processor failures
- **Health Monitoring**: Periodic health checks of payment processors

## Key Components

### 1. Payment Entity

The `Payment` entity stores information about each processed payment:

- `correlationId`: Unique identifier for the payment (UUID)
- `amount`: Payment amount (BigDecimal)
- `requestedAt`: Timestamp when the payment was requested (OffsetDateTime)
- `processorType`: Which processor handled the payment (DEFAULT or FALLBACK)

### 2. API Endpoints

The application exposes two main endpoints:

- `POST /payments`: Processes payment requests
- `GET /payments-summary`: Returns a summary of processed payments

### 3. Payment Processor Integration

The application intelligently routes payments to either:

- **Default Processor**: Lower fees, preferred when available
- **Fallback Processor**: Higher fees, used when default is unavailable

### 4. Smart Routing Strategy

The routing strategy considers:

- Health check status of each processor
- Circuit breaker state
- Response times

## Implementation Requirements

To complete the implementation, you need to:

1. **Update the Payment Entity**: Ensure it matches the database schema in init.sql
2. **Implement the API Endpoints**:
   - POST /payments endpoint to process payments
   - GET /payments-summary endpoint to return payment summaries
3. **Create Payment Processor Client**:
   - Implement health check monitoring
   - Implement circuit breaker pattern
   - Handle retries and fallbacks

## Building and Running

### Build the Application

```shell script
./mvnw package
```

### Build the Docker Image

```shell script
docker build -f src/main/docker/Dockerfile.jvm -t quarkus/quarinhas-jvm .
```

### Run with Docker Compose

```shell script
docker-compose up -d
```

## Testing

You can test the application using the k6 script provided in the Rinha de Backend repository:

```shell script
k6 run -e MAX_REQUESTS=850 rinha.js
```

## Resource Limits

The solution is configured to stay within the required resource limits:
- Total CPU: 1.5 units
- Total Memory: 350MB

## Performance Optimization

To achieve the best p99 performance:
- Minimize database queries
- Use Redis for caching
- Implement efficient health check monitoring
- Use circuit breakers to prevent cascading failures

## Implementation Notes

1. The application uses reactive programming with Mutiny for non-blocking I/O
2. PostgreSQL is configured with optimized indexes for fast queries
3. Redis is used to cache processor health status
4. Nginx is configured for optimal load balancing with keepalive connections
