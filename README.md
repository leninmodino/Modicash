# Modicash

[![CI](https://github.com/leninmodino/Modicash/actions/workflows/ci.yml/badge.svg)](https://github.com/leninmodino/Modicash/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-red)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F)

A Spring Boot service that simulates a **peer-to-peer (P2P) payment integration**: it takes a payment,
validates it against a set of business rules, sends it to a mock payment processor, and returns either a
transaction ID or a specific error code. You can use it from a web form or a REST API.

| Payment form | Result |
|---|---|
| ![Payment form](docs/payment-form.png) | ![Successful payment](docs/payment-result.png) |

## Run it

With Docker:

```bash
docker build -t modicash .
docker run -p 8080:8080 modicash
```

Or with Java 21 and Maven 3.9+:

```bash
mvn spring-boot:run
```

Then open <http://localhost:8080> for the form, or call the API at `POST http://localhost:8080/api/p2p-payment`.

## The API

```bash
curl -X POST http://localhost:8080/api/p2p-payment \
  -H "Content-Type: application/json" \
  -d '{
        "clientReference": "REF-1001",
        "senderAccountNumber": "1234567890",
        "receiverAccountNumber": "0987654321",
        "amount": 500,
        "currency": "NAD",
        "reference": "Lunch on me."
      }'
```

```json
{
  "status": "SUCCESS",
  "errorCode": null,
  "transactionId": "TXN-06F941859593",
  "message": "Payment processed successfully"
}
```

The API response leaves out `clientReference`; the web form shows it, so you can match a result to the
payment you sent.

## Rules and error codes

A payment is checked in the order of the error codes, and the first rule it breaks decides the answer.

| Code | When | HTTP status |
|---|---|---|
| `ERR001` | A field is missing or blank, the reference is longer than 50 characters, or the body is not readable JSON | 400 |
| `ERR002` | An account number is not at least 10 digits | 400 |
| `ERR003` | The currency is not `NAD` | 400 |
| `ERR004` | The amount is zero, negative, or has more than two decimal places | 400 |
| `ERR005` | The amount is over the 1,000.00 NAD transaction limit | 422 |
| `ERR006` | The processor fails. Send the reference `Trigger ERR006` to simulate this | 500 |

Every failure has the same shape:

```json
{
  "status": "FAILED",
  "errorCode": "ERR005",
  "transactionId": null,
  "message": "Amount exceeds transaction limit"
}
```

## How it is built

```mermaid
flowchart LR
    UI[Web form<br/>PaymentController] --> S[PaymentService]
    API[REST API<br/>PaymentRestController] --> S
    S --> P[PaymentStrategy<br/>P2PPaymentStrategy]
    P --> C[MockPaymentClient]
    C --> V[PaymentValidator]
```

- **Controllers** take the request from the form or the API. The REST controller turns each error code into
  its HTTP status, and answers an unreadable body with `ERR001` instead of a framework error page.
- **`PaymentService`** hands the payment to a **`PaymentStrategy`**. P2P is the only strategy today; another
  payment type would be a new strategy, with no change to the controllers.
- **`MockPaymentClient`** stands in for the external processor: it validates, simulates failures, and issues
  transaction IDs. Account numbers are masked in its logs (`******7890`).
- **`PaymentValidator`** holds every rule in one place, and **`PaymentError`** pairs each error code with its
  message and HTTP status, so the API, the form and the tests can't drift apart.
- Amounts are `BigDecimal`, never floating point.

## Tests

```bash
mvn verify
```

32 tests cover every rule and boundary (including exactly 1,000.00 and 1,000.01), each error code's HTTP
status through the API, and the web form, including a non-numeric amount. GitHub Actions runs them, and
builds the Docker image, on every push and pull request.

## Author

Lenin Modino Shinedima · [github.com/leninmodino](https://github.com/leninmodino)
