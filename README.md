# Modicash P2P Payment Integration

## Overview

Modicash is a **Spring Boot application** that simulates a **Peer-to-Peer (P2P) payment integration**.
It provides:

* A **REST API** for external integrations (curl/Postman).
* A **simple web UI** using **Thymeleaf + Bootstrap** to submit payment requests.
* A **mock payment client** that simulates an external payment processor.
---
# Setup Instructions

## 1. Prerequisites

* **Java 21**
* **Maven 3.9+**

---

## 2. Clone the repository

```bash
git clone https://github.com/leninmodino/Modicash.git
cd modicash
```

---

## 3. Build the project

```bash
mvn clean install
```

---

## 4. Run the application

```bash
mvn spring-boot:run
```

or run the main class:

```
ModicashApplication.java
```

---

## 5. Access the application

### Web UI

```
http://localhost:8080
```

### REST API

```
POST http://localhost:8080/api/p2p-payment
```

---

# Assumptions

The following assumptions were made during implementation:

1. **Supported Currency**

    * Only `NAD` currency is supported.

2. **Account Numbers**

    * Must be numeric and **at least 10 digits**.

3. **Transaction Limit**

    * Payments greater than **1000 NAD** return error `ERR005`.

4. **Client Reference**

    * The **UI requires `clientReference`** to track transactions.
    * **API responses do not include `clientReference`**.

5. **Internal Error Simulation**

    * If the request reference equals `"Trigger ERR006"`, the system simulates an internal processing error.

6. **Persistence**

    * No database was required; payment processing is simulated.

---

# How the Integration Was Implemented

The application follows a **layered architecture**.

## Controllers

### PaymentRestController

Handles REST API requests:

```
POST /api/p2p-payment
```

Returns a response suitable for **external integrations**`.

### PaymentController

Handles the **Thymeleaf UI** and displays responses in a modal popup.

---

## Service Layer

### PaymentService

Coordinates payment processing by delegating to the appropriate payment strategy.

---

## Processor

The project uses a **processor** to support different payment types.

```
PaymentStrategy (interface)
        │
        └── P2PPaymentStrategy
```
## Mock Integration Client

### MockPaymentClient

Simulates an external payment provider.

Responsibilities:

* Validate incoming requests
* Generate a transaction ID
* Return success or error responses
* Simulate internal failures


## DTO Layer

DTOs separate **API contracts** from internal logic.

Key DTOs:

* `PaymentRequestDTO`
* `PaymentResponseDTO`
* `PaymentResponseApiDTO`

This allows the **UI and API to return different response formats**.+
---
# Error Codes

| Code   | Description                      |
| ------ | -------------------------------- |
| ERR001 | Missing required field           |
| ERR002 | Invalid account number format    |
| ERR003 | Invalid currency                 |
| ERR004 | Invalid amount                   |
| ERR005 | Amount exceeds transaction limit |
| ERR006 | Internal processing error        |

---

# Curl Commands

### Successful Payment

```bash
curl -X POST http://localhost:8080/api/p2p-payment \
-H "Content-Type: application/json" \
-d '{
"clientReference":"REF-1001",
"senderAccountNumber":"1234567890",
"receiverAccountNumber":"0987654321",
"amount":500,
"currency":"NAD",
"reference":"Lunch on me."
}'
```

---

### ERR001 Missing Fields

```bash
curl -X POST http://localhost:8080/api/p2p-payment \
-H "Content-Type: application/json" \
-d '{
  "clientReference": "REF-20260313160101",
  "senderAccountNumber": "",
  "receiverAccountNumber": "0987654321",
  "amount": 500,
  "currency": "NAD",
  "reference": "Lunch payment"
}'
```

---

### ERR002 Invalid Account

```bash
curl -X POST http://localhost:8080/api/p2p-payment \
-H "Content-Type: application/json" \
-d '{
"clientReference":"REF-1002",
"senderAccountNumber":"123",
"receiverAccountNumber":"0987654321",
"amount":100,
"currency":"NAD",
"reference":"Test"
}'
```

---

### ERR003 Invalid Currency

```bash
curl -X POST http://localhost:8080/api/p2p-payment \
-H "Content-Type: application/json" \
-d '{
"clientReference":"REF-1003",
"senderAccountNumber":"1234567890",
"receiverAccountNumber":"0987654321",
"amount":100,
"currency":"USD",
"reference":"Test"
}'
```

---

### ERR004 Invalid Amount

```bash
curl -X POST http://localhost:8080/api/p2p-payment \
-H "Content-Type: application/json" \
-d '{
"clientReference":"REF-1004",
"senderAccountNumber":"1234567890",
"receiverAccountNumber":"0987654321",
"amount":0,
"currency":"NAD",
"reference":"Test"
}'
```

---

### ERR005 Amount Exceeds Limit

```bash
curl -X POST http://localhost:8080/api/p2p-payment \
-H "Content-Type: application/json" \
-d '{
"clientReference":"REF-1005",
"senderAccountNumber":"1234567890",
"receiverAccountNumber":"0987654321",
"amount":2000,
"currency":"NAD",
"reference":"Test"
}'
```

---

### ERR006 Internal Error

```bash
curl -X POST http://localhost:8080/api/p2p-payment \
-H "Content-Type: application/json" \
-d '{
"clientReference":"REF-1006",
"senderAccountNumber":"1234567890",
"receiverAccountNumber":"0987654321",
"amount":100,
"currency":"NAD",
"reference":"Trigger ERR006"
}'
```

---
# Author

Lenin Modino Shinedima

