# Gym Membership Management System

Backend REST API for managing gyms, membership plans and members.

## Requirements

- Java: 21
- Spring Boot: 4.0.6
- Database: H2 (in-memory)

## Requirements Coverage

- Gyms with unique names, address, phone number
- Membership plans per gym with type, price, duration and max members
- Members with full name, email, membershp start date and status
- Capacity checks for membership plans
- Revenue report grouped by gym and currency

## Build and Run

```bash
./mvnw clean test
```

```bash
./mvnw spring-boot:run
```

Base URL: `http://localhost:8080`

## REST API

Base URL: http://localhost:8080

### Endpoints

#### Create a gym

- POST /api/gyms
- Body:

```json
{
  "name": "City Fit",
  "address": "Street",
  "phoneNumber": "123456789"
}
```

#### List all gyms

- GET /api/gyms

#### Create a membership plan for a gym

- POST /api/gyms/{gymId}/membership-plans
- Body:

```json
{
  "name": "Pro",
  "type": "PREMIUM",
  "monthlyPrice": 100.0,
  "currency": "PLN",
  "durationMonths": 6,
  "maxMembers": 50
}
```

#### List membership plans for a gym

- GET /api/gyms/{gymId}/membership-plans

#### Register a member to a plan

- POST /api/membership-plans/{planId}/members
- Body:

```json
{
  "fullName": "Anna Kowalska",
  "email": "anna@gmail.com"
}
```

#### List all members

- GET /api/members

#### Cancel a membership

- PATCH /api/members/{memberId}/cancel

#### Revenue report by gym and currency

- GET /api/gyms/revenue-report

## Notes

- Membership `startDate` and `status` are set automatically on registration
- Validation errors return 400, duplicates return 409, not found returns 404
