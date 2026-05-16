# 🏥 Hospital Management System
> Full-stack Spring Boot REST API — patients, doctors, scheduling, ward/bed management, medical records, and billing.

---

## 🚀 Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Security | Spring Security + JWT |
| Database | MySQL 8 |
| ORM | Spring Data JPA / Hibernate |
| API Docs | Swagger / OpenAPI 3 |
| Build | Maven |
| Testing | JUnit 5 + MockMvc (H2) |

---

## 📁 Project Structure

```
hospital-management/
├── src/main/java/com/hospital/
│   ├── config/          # Security, Swagger, App config, DataSeeder
│   ├── controller/      # REST controllers (8 controllers)
│   ├── dto/             # Request/Response DTOs
│   ├── entity/          # JPA entities (12 entities)
│   ├── enums/           # Role, Gender, BedStatus, BillStatus, etc.
│   ├── exception/       # Custom exceptions + GlobalExceptionHandler
│   ├── repository/      # Spring Data repositories
│   ├── security/        # JWT utils + auth filter
│   └── service/         # Business logic (8 services)
└── src/test/            # Integration tests (H2 in-memory)
```

---

## ⚙️ Setup & Run

### 1. Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8

### 2. Configure database
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hospital_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 3. Run
```bash
mvn spring-boot:run
```

### 4. Access Swagger UI
```
http://localhost:8080/swagger-ui.html
```

On first run the DataSeeder auto-creates sample users, departments, doctors, wards, and beds.

---

## 🔐 Default Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Doctor | `doctor1` | `doctor123` |
| Receptionist | `receptionist1` | `recep123` |

---

## 📋 API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login → get JWT |

### Patients
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/patients` | Register patient |
| GET | `/api/patients` | List all (paginated) |
| GET | `/api/patients/{id}` | Get by ID |
| GET | `/api/patients/pid/{patientId}` | Get by PAT-XXXXXX |
| GET | `/api/patients/search?query=` | Search patients |
| PUT | `/api/patients/{id}` | Update patient |
| DELETE | `/api/patients/{id}` | Deactivate patient |

### Doctors
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/doctors` | Add doctor |
| GET | `/api/doctors` | List all (paginated) |
| GET | `/api/doctors/{id}` | Get by ID |
| GET | `/api/doctors/search?query=` | Search doctors |
| GET | `/api/doctors/specializations` | All specializations |
| GET | `/api/doctors/specialization/{spec}` | By specialization |
| PUT | `/api/doctors/{id}` | Update doctor |
| POST | `/api/doctors/{id}/schedules` | Create schedule |
| GET | `/api/doctors/{id}/schedules` | Get schedules |
| GET | `/api/doctors/{id}/schedules/available` | Available slots |
| PATCH | `/api/doctors/schedules/{id}/toggle` | Toggle availability |

### Appointments
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/appointments` | Book appointment |
| GET | `/api/appointments/{id}` | Get by ID |
| GET | `/api/appointments/today` | Today's appointments |
| GET | `/api/appointments/patient/{id}` | Patient's appointments |
| GET | `/api/appointments/doctor/{id}` | Doctor's appointments |
| PATCH | `/api/appointments/{id}/status` | Update status |
| DELETE | `/api/appointments/{id}` | Cancel |

### Wards & Beds
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/wards` | Create ward |
| GET | `/api/wards` | All wards |
| POST | `/api/wards/{wardId}/beds` | Add bed to ward |
| GET | `/api/wards/{wardId}/beds` | Beds in ward |
| GET | `/api/wards/beds/available` | All available beds |
| PATCH | `/api/wards/beds/{id}/status` | Update bed status |

### Admissions
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/admissions` | Admit patient |
| GET | `/api/admissions/current` | All current admissions |
| GET | `/api/admissions/{id}` | Get by ID |
| GET | `/api/admissions/patient/{id}` | Patient admission history |
| POST | `/api/admissions/{id}/discharge` | Discharge patient |

### Medical Records
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/medical-records` | Create record |
| GET | `/api/medical-records/{id}` | Get by ID |
| GET | `/api/medical-records/patient/{id}` | Patient history |
| GET | `/api/medical-records/doctor/{id}` | Doctor's records |
| PUT | `/api/medical-records/{id}` | Update record |

### Billing
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/bills` | Generate bill |
| GET | `/api/bills/{id}` | Get by ID |
| GET | `/api/bills/patient/{id}` | Patient bills |
| GET | `/api/bills/status/{status}` | Filter by status |
| POST | `/api/bills/{id}/pay` | Process payment |
| PATCH | `/api/bills/{id}/cancel` | Cancel bill |
| GET | `/api/bills/stats/today-revenue` | Today's revenue |
| GET | `/api/bills/stats/outstanding` | Outstanding amount |

### Dashboard
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/dashboard` | Hospital stats overview |

---

## 🔒 Role-Based Access

| Role | Access |
|------|--------|
| ADMIN | Full access to everything |
| DOCTOR | Patients, appointments, medical records |
| NURSE | Patients, appointments, admissions |
| RECEPTIONIST | Patients, appointments, billing |
| PATIENT | Read own data |

---

## 🧪 Running Tests

```bash
mvn test
```

Tests use H2 in-memory database — no MySQL needed for testing.

---

## 💡 Sample Request — Book Appointment

```http
POST /api/appointments
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "patientId": 1,
  "doctorId": 1,
  "appointmentDate": "2025-02-01",
  "appointmentTime": "10:00",
  "reason": "Chest pain checkup"
}
```

## 💡 Sample Request — Generate Bill

```http
POST /api/bills
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "patientId": 1,
  "consultationCharge": 800,
  "bedCharge": 1500,
  "labCharge": 500,
  "medicineCharge": 250,
  "discountPercent": 5,
  "taxPercent": 18,
  "notes": "OPD bill",
  "billItems": [
    { "description": "ECG", "quantity": 1, "unitPrice": 300 },
    { "description": "Blood test", "quantity": 1, "unitPrice": 200 }
  ]
}
```
