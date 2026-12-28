# Payment service

Spring Boot service that records a payment against an order in Aurora and publishes an Avro `PaymentEvent` to MSK topic `shopsphere.payments`. The Glue Schema Registry holds the Avro contract. MSK authentication is IAM. Flyway owns the payments table. RDS Proxy is the database endpoint, and External Secrets mounts the login that the Aurora Lambda created.

## API

The gateway exposes `/api/payments` and rewrites it to these paths.

- `POST /api/v1/payments/create-order`
- `POST /api/v1/payments/verify`

## Run

```bash
mvn test
mvn spring-boot:run
```
