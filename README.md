# 📌 README.md (Enhanced)

# 🏥 MediAI Care – Smart Healthcare Appointment & Prescription Management System

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8-blue)
![JWT](https://img.shields.io/badge/Auth-JWT-success)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5-purple)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

MediAI Care is a **full-stack healthcare management platform** that streamlines doctor discovery, appointment scheduling, prescription management, and secure user authentication. Built using **Java Spring Boot**, **MySQL**, and a responsive **HTML/CSS/JavaScript** frontend, the project demonstrates enterprise-level backend development and REST API design.

---

# 📖 Table of Contents

* Overview
* Features
* Technology Stack
* System Architecture
* Project Structure
* Installation
* Configuration
* Running the Application
* API Documentation
* User Roles
* Frontend Pages
* Database
* Security
* Testing
* Future Enhancements
* Author

---

# 🚀 Project Overview

The primary goal of MediAI Care is to digitize healthcare appointment management while providing a clean and secure platform for patients and doctors.

The application supports:

* Secure JWT Authentication
* Patient Registration & Login
* Doctor Login & Dashboard
* Appointment Booking
* Appointment Confirmation & Completion
* Prescription Management
* Dashboard Statistics
* Profile Management
* REST APIs documented with Swagger

---

# ✨ Key Features

## 👤 Authentication

* User Registration
* Secure Login
* JWT Token Authentication
* BCrypt Password Encryption
* Role-Based Authorization
* Session Management
* Profile Update

---

## 🧑‍💼 Patient Features

* Register Account
* Login Securely
* Browse Available Doctors
* Search Doctors
* Book Appointments
* View Appointment History
* Cancel Appointments
* View Prescriptions
* Update Personal Profile

---

## 👨‍⚕️ Doctor Features

* Doctor Login
* Dashboard Overview
* View Assigned Appointments
* Confirm Appointments
* Complete Appointments
* Create Medical Prescriptions
* View Prescription Records
* Manage Profile Information

---

## 📊 Dashboard

Provides:

* Total Doctors
* Total Patients
* Total Appointments
* Revenue Overview
* Today's Appointments
* Appointment Status Statistics

---

# 🛠 Technology Stack

## Backend

* Java 17
* Spring Boot
* Spring Security
* Spring Data JPA
* Hibernate
* JWT Authentication
* Maven

## Frontend

* HTML5
* CSS3
* JavaScript (ES6)
* Bootstrap 5
* SweetAlert2
* Font Awesome

## Database

* MySQL 8

## Development Tools

* Eclipse IDE
* VS Code
* Swagger UI
* MySQL Workbench
* Git & GitHub

---

# 🏗 System Architecture

```text
Browser
        │
        ▼
HTML + CSS + JavaScript + Bootstrap
        │
        ▼
REST API (Spring Boot)
        │
 ┌───────────────┐
 │ Controllers   │
 ├───────────────┤
 │ Services      │
 ├───────────────┤
 │ Repositories  │
 └───────────────┘
        │
        ▼
     Hibernate
        │
        ▼
      MySQL Database
```

---

# 📂 Project Structure

```text
MediAI-Care
│
├── backend
│   ├── controller
│   ├── service
│   ├── repository
│   ├── entity
│   ├── dto
│   ├── config
│   ├── security
│   └── resources
│
├── frontend
│   ├── css
│   ├── js
│   ├── images
│   ├── pages
│   └── index.html
│
├── database
│   └── schema.sql
│
└── README.md
```

---

# ⚙ Installation Guide

## Clone Repository

```bash
git clone https://github.com/your-username/mediai-care.git
```

```bash
cd mediai-care
```

---

## Configure MySQL

Create a database:

```sql
CREATE DATABASE mediai_care_db;
```

Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mediai_care_db
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
```

---

# ▶ Running the Backend

Run the Spring Boot application:

```
MediAiCareApplication.java
```

Backend URL:

```
http://localhost:8080
```

---

# 🌐 Running the Frontend

Open the frontend using VS Code Live Server or any local web server.

Example:

```
http://127.0.0.1:5500
```

---

# 📚 API Documentation

Swagger UI:

```
http://localhost:8080/swagger-ui/index.html
```

---

# 🔑 Main REST APIs

## Authentication

| Method | Endpoint             |
| ------ | -------------------- |
| POST   | `/api/auth/register` |
| POST   | `/api/auth/login`    |
| GET    | `/api/auth/profile`  |
| PUT    | `/api/auth/profile`  |

---

## Doctors

| Method | Endpoint                 |
| ------ | ------------------------ |
| GET    | `/api/doctors`           |
| GET    | `/api/doctors/{id}`      |
| GET    | `/api/doctors/search`    |
| GET    | `/api/doctors/top-rated` |

---

## Appointments

| Method | Endpoint                           |
| ------ | ---------------------------------- |
| POST   | `/api/appointments`                |
| GET    | `/api/appointments`                |
| GET    | `/api/appointments/doctor/{email}` |
| PUT    | `/api/appointments/{id}/confirm`   |
| PUT    | `/api/appointments/{id}/complete`  |
| PUT    | `/api/appointments/{id}/cancel`    |

---

## Prescriptions

| Method | Endpoint                               |
| ------ | -------------------------------------- |
| POST   | `/api/prescriptions`                   |
| GET    | `/api/prescriptions/appointment/{id}`  |
| GET    | `/api/prescriptions/doctor/{doctorId}` |

---

## Dashboard

| Method | Endpoint               |
| ------ | ---------------------- |
| GET    | `/api/dashboard/stats` |

---

# 👥 User Roles

## Patient

* Register/Login
* Book Appointments
* Cancel Appointments
* View Prescriptions
* Manage Profile

## Doctor

* Login
* View Dashboard
* Confirm Appointments
* Complete Appointments
* Issue Prescriptions
* Manage Profile

## Admin

* Monitor Dashboard Statistics
* Manage Healthcare System *(expandable in future versions)*

---

# 📱 Frontend Pages

### Landing

* Home
* Login
* Register

### Patient

* Doctors Listing
* My Appointments
* My Prescriptions
* Profile

### Doctor

* Dashboard
* Doctor Appointments
* Doctor Prescriptions
* Doctor Profile

---

# 🔒 Security Features

* JWT Authentication
* BCrypt Password Encryption
* Spring Security
* Stateless Session Management
* CORS Configuration
* Role-Based Authorization
* Request Validation

---

# 🗄 Database Design

Main tables:

* users
* doctors
* appointments
* prescriptions
* chatbot_history

Relationships:

* One Patient → Many Appointments
* One Doctor → Many Appointments
* One Appointment → One Prescription

---

# 🧪 Testing

The project has been tested using:

* Swagger UI
* Browser-based Frontend
* MySQL
* REST APIs

### Successfully Verified

* ✅ User Registration
* ✅ User Login
* ✅ Doctor Login
* ✅ JWT Authentication
* ✅ Appointment Booking
* ✅ Appointment Confirmation
* ✅ Appointment Completion
* ✅ Prescription Creation
* ✅ Profile Update

---

# 📈 Future Enhancements

* Admin Management Module
* Manage Doctors
* Manage Patients
* View All Appointments
* Email Notifications
* SMS Notifications
* Video Consultation
* Online Payments
* Medical Report Uploads
* AI Health Assistant
* Analytics Dashboard
* Mobile Application

---

# 🤝 Contributing

Contributions are welcome.

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to GitHub
5. Open a Pull Request

---

# 📄 License

This project is intended for educational, learning, and portfolio purposes.

---

# 👨‍💻 Author

**Sudeep S**

**Java Full Stack Developer**

* Java • Spring Boot • MySQL • REST APIs
* HTML • CSS • JavaScript • Bootstrap
* JWT Authentication • Hibernate • Maven

⭐ If you found this project useful, consider giving it a **star** on GitHub!
