# Academic ERP – Course Management System

An Academic Enterprise Resource Planning (ERP) application developed using **Spring Boot, React, and PostgreSQL**. The system provides secure authentication and role-based access to manage academic courses and their prerequisite relationships.

## 📌 Project Overview

Academic ERP is a web-based course management system designed to simplify academic course administration.

The application allows authorized Admin users to create, view, update, and delete courses, while regular Users can view available courses and their prerequisite information.

Authentication is implemented using Google OAuth 2.0, and access to protected operations is controlled through role-based authorization.

## ✨ Features

### Authentication and Authorization
- Google OAuth 2.0 authentication.
- Secure session-based authentication.
- Role-based access control with two roles:
  - **ADMIN:** Can create, view, update, and delete courses.
  - **USER:** Can view courses and prerequisite information.
- Admin access is assigned based on configured email addresses.
- CSRF protection for state-changing requests.

### Course Management
- View all available courses.
- Create new courses (Admin only).
- Update existing course details (Admin only).
- Delete courses (Admin only).
- Validate course details before saving.
- Prevent duplicate course codes.
- Handle invalid requests with appropriate HTTP error responses.

### Prerequisite Management
- Assign prerequisites to courses.
- View existing prerequisite relationships.
- Update prerequisite relationships.
- Prevent a course from being its own prerequisite.
- Detect circular prerequisite dependencies.
- Maintain prerequisite relationships using course IDs.
- Clean up associated prerequisite relationships when a course is deleted.

## 🛠️ Technology Stack

| Component | Technology |
|---|---|
| Frontend | React |
| Build Tool | Vite |
| Backend | Java, Spring Boot |
| Security | Spring Security, OAuth 2.0 |
| Authentication Provider | Google |
| Database | PostgreSQL |
| API Communication | REST APIs |
| HTTP Client | Axios |
| Build Tool (Backend) | Maven |

## 🏗️ Application Architecture

The application follows a frontend-backend architecture:

1. **React Frontend:** Provides the user interface for login, course management, and prerequisite management.
2. **Spring Boot Backend:** Handles REST API requests, business logic, validation, and authorization.
3. **PostgreSQL Database:** Stores user information, course details, and prerequisite relationships.
4. **Google OAuth 2.0:** Handles user authentication.

## 📂 Project Structure

```text
academic-erp/
│
├── src/
│   └── main/
│       ├── java/com/academic/erp/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── exception/
│       │   ├── repository/
│       │   └── service/
│       │
│       └── resources/
│           └── application.properties
│
├── frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── api.js
│   │   ├── App.css
│   │   └── PrerequisiteManager.jsx
│   ├── package.json
│   └── index.html
│
├── pom.xml
├── mvnw
├── .gitignore
└── README.md
```

## ⚙️ Prerequisites

Install the following before running the application:

- Java 17 or compatible version required by the project.
- PostgreSQL.
- Node.js and npm.
- Git.
- Google OAuth 2.0 credentials.

## 🚀 Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/tejaswi610/Academic-erp.git
cd Academic-erp
```

### 2. Configure PostgreSQL

Start PostgreSQL and create the database:

```sql
CREATE DATABASE academic_erp;
```

Configure the database connection in `src/main/resources/application.properties`.

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/academic_erp
spring.datasource.username=YOUR_DB_USERNAME
spring.datasource.password=YOUR_DB_PASSWORD
```

Use your own PostgreSQL credentials.

### 3. Configure Google OAuth 2.0

Create OAuth 2.0 credentials in the Google Cloud Console.

Configure the following:

**Authorized JavaScript origin:**

```text
http://localhost:5173
```

**Authorized redirect URI:**

```text
http://localhost:8080/login/oauth2/code/google
```

Set the required environment variables in the terminal where you run the backend:

```bash
export GOOGLE_CLIENT_ID="YOUR_GOOGLE_CLIENT_ID"
export GOOGLE_CLIENT_SECRET="YOUR_GOOGLE_CLIENT_SECRET"
export ADMIN_EMAILS="your-admin-email@gmail.com"
```

Add the permitted Google accounts as test users if the OAuth application is in Testing mode.

**Important:** Never commit OAuth client secrets, database passwords, or other credentials to GitHub.

### 4. Run the Spring Boot Backend

From the project root:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

### 5. Run the React Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

Open the frontend URL in your browser and sign in using Google.

## 🔗 API Endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/auth/me` | Get logged-in user details | Authenticated |
| GET | `/api/courses` | Retrieve courses | ADMIN / USER |
| GET | `/api/courses/{id}` | Retrieve a course | ADMIN / USER |
| POST | `/api/courses` | Create a course | ADMIN |
| PUT | `/api/courses/{id}` | Update a course | ADMIN |
| DELETE | `/api/courses/{id}` | Delete a course | ADMIN |
| GET | `/api/courses/{courseId}/prerequisites` | Get prerequisites | ADMIN / USER |
| PUT | `/api/courses/{courseId}/prerequisites` | Update prerequisites | ADMIN |

## 🔐 Security

The application incorporates the following security mechanisms:

- Google OAuth 2.0 for authentication.
- Spring Security for endpoint protection.
- Role-based authorization for Admin and User operations.
- CSRF protection for state-changing operations.
- CORS configuration for frontend-backend communication.
- Environment variables for sensitive configuration.
- Server-side validation of course data.

## 🧪 API Testing

The REST APIs can be tested using Postman.

The following scenarios are covered:

| Test Scenario | Expected HTTP Status |
|---|---|
| Retrieve courses successfully | 200 OK |
| Create a course successfully | 200 OK or 201 Created, depending on controller configuration |
| Duplicate course code | 409 Conflict |
| Invalid course details | 400 Bad Request |
| Normal User attempts Admin-only operation | 403 Forbidden |



## 👩‍💻 Author

**Tejaswi**

GitHub: [tejaswi610](https://github.com/tejaswi610)

---

*Academic ERP – Course Management System*
