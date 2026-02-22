# 🔧 SkillConnect — Rural Skill Development & Job Connect Portal

> *Connecting Rural Skilled Workers to City Customers*
> A simplified **Urban Company / UrbanClap** for Rural India 🇮🇳

---

## 🌟 Problem Statement

Skilled workers in villages (carpenters, electricians, plumbers, painters) have **no platform** to reach customers in cities. Simultaneously, people in cities struggle to find **trusted, verified local workers**.

**SkillConnect bridges this gap.**

---

## 🚀 Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Core language |
| Spring Boot 3.2 | Backend framework |
| Spring Security + JWT | Role-based authentication |
| Spring Data JPA + H2/MySQL | Database & ORM |
| Spring Mail | Email notifications |
| Spring Scheduler | Automated reminders |
| Razorpay (simulated) | Advance payment gateway |
| Swagger / OpenAPI | Interactive API docs |
| Lombok | Boilerplate reduction |
| Maven | Build tool |

---

## 👥 User Roles

| Role | Access |
|---|---|
| **ADMIN** | Verify workers, view dashboard, manage all bookings |
| **CUSTOMER** | Search workers, book jobs, pay advance, leave reviews |
| **WORKER** | Create profile, manage availability, view assigned jobs |

---

## 📁 Project Structure

```
src/main/java/com/skillconnect/
├── config/          # Security, Swagger, DataInitializer
├── controller/      # Auth, Worker, Booking, Review, Admin
├── dto/             # Request/Response DTOs
├── entity/          # User, WorkerProfile, Booking, Review
├── enums/           # Role, SkillCategory, BookingStatus, PaymentStatus
├── exception/       # Global exception handling
├── repository/      # JPA repositories with custom queries
├── security/        # JWT filter & utilities
└── service/         # Business logic + Email + Scheduler
```

---

## ✅ Features

- 🔐 **JWT Authentication** with role-based access (ADMIN / CUSTOMER / WORKER)
- 👷 **Worker Profiles** with skill, location, daily rate, experience
- 🔍 **Smart Search** — filter workers by skill + state + district + price range
- ✅ **Admin Verification** — trust badge system for verified workers
- 📅 **Booking System** — book workers with date conflict prevention
- 💳 **Razorpay Integration** — advance payment (20% of total) on booking
- 📧 **Email Notifications** — booking confirmation, job alerts, reminders
- ⏰ **Automated Reminders** — daily scheduler sends next-day job reminders to workers
- ⭐ **Review & Rating System** — auto-updates worker average rating
- 📊 **Admin Dashboard** — total workers, bookings, pending verifications

---

## ⚡ Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Eclipse IDE with **Lombok plugin** installed

### Install Lombok in Eclipse (Important!)
1. Download `lombok.jar` from https://projectlombok.org/download
2. Run: `java -jar lombok.jar`
3. Install → Restart Eclipse

### Run the Project

```bash
# Clone or unzip the project
cd skill-connect

# Run with Maven
mvn spring-boot:run
```

### Access Points

| URL | Description |
|---|---|
| `http://localhost:8080/swagger-ui.html` | 📄 Interactive API Documentation |
| `http://localhost:8080/h2-console` | 🗄️ H2 Database Console |

---

## 🧪 Quick Test Guide

### Step 1 — Login as Admin (pre-seeded)
```
POST /api/auth/login
{ "email": "admin@skillconnect.in", "password": "admin123" }
```

### Step 2 — Register a Worker
```json
POST /api/auth/register
{
  "name": "Ramesh Kumar",
  "email": "ramesh@example.com",
  "password": "password123",
  "phone": "9876543210",
  "city": "Pune",
  "state": "Maharashtra",
  "role": "WORKER"
}
```

### Step 3 — Create Worker Profile
```json
POST /api/workers/profile  (with Worker JWT)
{
  "skillCategory": "ELECTRICIAN",
  "skillDescription": "Expert in home wiring and electrical repairs",
  "experienceYears": 5,
  "dailyRate": 800,
  "village": "Kolhapur",
  "district": "Kolhapur",
  "state": "Maharashtra",
  "pincode": "416001"
}
```

### Step 4 — Admin Verifies the Worker
```
PATCH /api/admin/workers/{workerId}/verify  (with Admin JWT)
```

### Step 5 — Register a Customer & Search Workers
```
GET /api/workers/search?skill=ELECTRICIAN&state=Maharashtra
```

### Step 6 — Book the Worker
```json
POST /api/bookings  (with Customer JWT)
{
  "workerId": 1,
  "bookingDate": "2026-03-15",
  "numberOfDays": 2,
  "workDescription": "Fix all lights and fans in my 3BHK flat",
  "workAddress": "Flat 204, Rose Apartments, Pune",
  "workCity": "Pune"
}
```

### Step 7 — Verify Payment (simulates Razorpay)
```json
POST /api/bookings/verify-payment
{
  "razorpayOrderId": "<orderId from booking response>",
  "razorpayPaymentId": "pay_test_12345",
  "razorpaySignature": "test_signature"
}
```

---

## 💳 Razorpay Integration Notes

- Booking creates a **Razorpay Order** (simulated in dev mode)
- Customer pays **20% advance** to confirm the booking
- On payment verification, emails are sent to both parties
- On cancellation, refund is processed automatically

To use real Razorpay, add your keys to `application.properties`:
```properties
razorpay.key.id=rzp_test_xxxxx
razorpay.key.secret=your_secret
```

---

## 📧 Email Setup (Gmail)

```properties
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

Generate Gmail App Password: Google Account → Security → App Passwords

---

## 🛠️ Available Skill Categories

`CARPENTER` `ELECTRICIAN` `PLUMBER` `PAINTER` `MASON` `WELDER`
`MECHANIC` `GARDENER` `CLEANER` `COOK` `TAILOR` `DRIVER`
`AC_TECHNICIAN` `PEST_CONTROL` `SECURITY_GUARD` `OTHER`

---

## 🔮 Future Improvements

- [ ] Real Razorpay SDK integration
- [ ] OTP-based phone verification (Twilio)
- [ ] React.js frontend dashboard
- [ ] Geolocation-based worker search
- [ ] Worker earnings dashboard
- [ ] PDF invoice generation
- [ ] Docker + deployment on AWS/Railway

---

## 💬 Interview Talking Points

> *"I built SkillConnect — a backend API similar to Urban Company, targeting rural India's employment gap. It features JWT-based role authentication for Admin, Customer, and Worker roles, a Razorpay advance payment flow, automated email notifications using Spring Mail, a daily scheduler for job reminders, and a rating system that auto-recalculates worker averages. The tech stack is Java 17, Spring Boot 3.2, Spring Security, JPA with H2/MySQL, and Swagger for documentation."*

---

## 📄 License

MIT — Free to use for learning and portfolio purposes.
