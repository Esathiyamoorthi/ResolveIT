# ResolveIT – AI-Powered IT Helpdesk & Ticket Management System

ResolveIT is a web-based IT Helpdesk and Ticket Management System built using Java, Spring Boot, Spring Security, MySQL, and Spring AI.

It helps organizations manage employee IT issues through a centralized platform where employees can raise support tickets, agents can resolve technical problems, and administrators can manage users, tickets, and support activities.

ResolveIT also includes an AI-powered assistance system using Spring AI. It can summarize ticket conversations, suggest responses, analyze screenshots, recommend agents, and help administrators understand ticket data.

The AI can run locally using Ollama, so an external API key is not required when using the local AI configuration.

---

## 1. Project Overview

In many organizations, employees report IT problems through emails, phone calls, or direct communication with support teams.

This approach can create several challenges:

- Difficulty tracking reported issues.
- Delays in resolving technical problems.
- Lack of centralized ticket management.
- Difficulty assigning tasks to support agents.
- No clear visibility into ticket status.
- Repeated troubleshooting for similar problems.
- Difficulty monitoring support team activities.

ResolveIT addresses these challenges by providing a centralized helpdesk platform with ticket management, a searchable Help Center, role-based access, and AI-assisted support.

## 2. Project Objectives

- Provide a centralized platform for reporting IT issues.
- Implement secure employee authentication.
- Allow employees to create and track support tickets.
- Enable administrators to assign tickets to support agents.
- Allow agents to manage and resolve assigned tickets.
- Track ticket priorities and statuses.
- Provide role-based access control.
- Maintain technical documentation through a Knowledge Base.
- Use AI to assist with ticket analysis and support responses.
- Improve support team productivity.

## 3. Key Features

### For Everyone

- User registration and login.
- Dashboard with ticket counts and status breakdown.
- Create support tickets with title, description, and priority.
- Edit tickets while they are still Open.
- View ticket details and status.
- Add comments to tickets.
- Search and filter tickets by text, status, and priority.
- Search and read Knowledge Base articles.
- Receive suggested Help Center articles while entering ticket titles.
- Update profile information and account settings.
- Dark and light themes.
- Responsive interface for mobile devices.
- Sensitive data masking for passwords, card numbers, and ID numbers in ticket and comment text.

### For Support Agents

- View assigned tickets.
- Update ticket status.
- Manage ticket conversations.
- Set availability to Available or Away.
- Use predefined reply templates.
- Publish and edit Knowledge Base articles.
- Generate AI-assisted ticket replies.
- Convert resolved tickets into Knowledge Base article drafts.

### For Administrators

- View all tickets.
- Assign tickets to agents.
- View paginated ticket lists.
- Filter tickets by status.
- Export ticket information as CSV.
- Promote users to Agent or Admin.
- Enable or disable user accounts.
- View AI-powered insights.
- Detect similar issues and potential outages.
- Generate shift handover summaries.
- Ask questions about ticket data using AI.

## 4. AI-Powered Features

ResolveIT integrates Spring AI to provide intelligent assistance for employees, support agents, and administrators.

| AI Feature | Access | Description |
|---|---|---|
| Screenshot to Ticket | Everyone | Analyzes an error screenshot and fills in ticket details |
| Catch Me Up | Ticket participants | Summarizes long ticket conversations |
| Draft Reply | Agent, Admin | Suggests replies using Knowledge Base articles |
| Draft Article | Agent, Admin | Converts resolved tickets into article drafts |
| Suggest Agent | Admin | Recommends an agent based on workload and similar tickets |
| Outage Detector | Admin | Groups tickets related to the same technical issue |
| Ask Your Data | Admin | Answers questions about ticket statistics |
| Shift Handover | Admin | Generates a summary of recent support activities |

### AI Safety

- AI-generated content is treated as a draft or suggestion.
- Users review suggestions before saving or sending them.
- Draft replies use Knowledge Base articles as their reference.
- Ask Your Data uses AI to select filters such as status, priority, and dates. It does not allow AI to write SQL queries.
- Sensitive information is masked before AI processing.
- AI functionality depends on the configured AI provider.

## 5. Technologies Used

| Technology | Purpose |
|---|---|
| Java 21+ | Backend programming |
| Spring Boot | Application development |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| BCrypt | Password hashing |
| Spring AI | AI integration |
| Ollama | Local AI model execution |
| Anthropic Claude | Optional cloud AI provider |
| MySQL 8 | Database |
| HTML | Frontend structure |
| CSS | Frontend styling |
| JavaScript | Frontend functionality |
| Maven | Dependency management |
| Postman | API testing |

## 6. System Roles

### Employee

- Register and log in.
- Create IT support tickets.
- View personal tickets.
- Track ticket status.
- View ticket details.
- Add comments.
- Search the Help Center.
- Use AI-assisted ticket creation.

### Support Agent

- Log in securely.
- View assigned tickets.
- Update ticket status.
- Communicate with employees through comments.
- Manage Knowledge Base articles.
- Use AI-generated reply suggestions.
- Publish solutions for common problems.

### Administrator

- Manage users and roles.
- View all tickets.
- Assign tickets to support agents.
- Monitor ticket management activities.
- Manage user account status.
- Access AI-powered reports and insights.

## 7. Main Application Modules

### 7.1 User Management

Handles registration, authentication, user profiles, and account management.

Features:
- User registration.
- User login.
- Email uniqueness validation.
- BCrypt password hashing.
- JWT authentication.
- Role-based access control.
- Profile management.
- Password change.
- Account activation and deactivation.

### 7.2 Ticket Management

Allows employees to report technical issues.

Each ticket contains:

- Ticket ID
- Title
- Description
- Priority
- Status
- Created date
- Updated date
- Created by
- Assigned agent

Available ticket statuses:

- OPEN
- IN_PROGRESS
- RESOLVED
- CLOSED

Available priorities:

- LOW
- MEDIUM
- HIGH
- CRITICAL

### 7.3 Ticket Assignment

Administrators can assign tickets to support agents.

The system checks agent roles and supports AI-assisted agent recommendations based on workload and similar tickets.

### 7.4 Ticket Comments

Employees, assigned agents, and administrators can communicate through ticket comments.

Comments are restricted to authorized ticket participants.

### 7.5 Knowledge Base / Help Center

The Knowledge Base stores technical documentation and solutions to common IT problems.

Features:
- Search articles.
- Read troubleshooting documentation.
- Organize technical information.
- Suggest matching articles while creating tickets.
- Allow agents and administrators to publish and edit articles.
- Allow administrators to delete articles.
- Generate article drafts from resolved tickets using AI.

### 7.6 Ticket Filtering and Pagination

Administrators can view tickets using pagination and filter them by status.

The system also supports ticket searching and priority filtering.

### 7.7 AI Assistance

Uses Spring AI to connect the application with a configured AI provider.

Supported configurations include local Ollama models and an optional Anthropic provider.

## 8. Application Architecture

ResolveIT follows a layered architecture to separate responsibilities and improve maintainability.

### Architecture Flow

```text
          Frontend
     HTML / CSS / JavaScript
               |
               v
          REST APIs
               |
               v
          Controller
               |
               v
            Service
               |
               v
          Repository
               |
               v
             MySQL

               |
               v
          Spring AI
               |
        +------+------+
        |             |
        v             v
      Ollama       Anthropic
      Local         Cloud
```

### Responsibilities

- **Controller:** Receives HTTP requests and returns responses.
- **Service:** Contains business logic.
- **Repository:** Communicates with the database.
- **Entity:** Represents database tables.
- **DTO:** Transfers data between the client and application.
- **Mapper:** Converts entities into DTOs and vice versa.
- **Security:** Handles authentication and authorization.
- **AI Service:** Integrates AI functionality into the application.

## 9. Project Structure

```text
src/main/java/com/resolveit/resolveitapp/
│
├── ai/
│   └── AiClient
│
├── config/
│   ├── SecurityConfig
│   ├── PasswordConfig
│   └── DataInitializer
│
├── controller/
│   ├── AuthController
│   ├── TicketController
│   ├── AgentTicketController
│   ├── AdminTicketController
│   ├── AdminUserController
│   ├── AccountController
│   ├── CommentController
│   ├── ArticleController
│   └── AiController
│
├── dto/
│   └── Request and Response DTOs
│
├── enm/
│   ├── Role
│   ├── TicketStatus
│   └── TicketPriority
│
├── entity/
│   ├── User
│   ├── Ticket
│   ├── Comment
│   ├── Article
│   └── Incident
│
├── exception/
│   ├── Custom Exceptions
│   └── GlobalExceptionHandler
│
├── mapper/
│   └── Entity and DTO Mappers
│
├── repository/
│   └── Spring Data JPA Repositories
│
├── security/
│   ├── JwtService
│   └── JwtAuthenticationFilter
│
├── service/
│   ├── Service Interfaces
│   └── AiService
│
├── serviceImpl/
│   └── Service Implementations
│
└── util/
    └── SensitiveDataMasker

src/main/resources/
│
├── application.properties
│
└── static/
    ├── index.html
    ├── css/
    │   └── style.css
    └── js/
        └── app.js
```

## 10. Database Design

ResolveIT uses MySQL 8 to store application data.

### User Table

Stores employee, agent, and administrator information.

| Column | Description |
|---|---|
| id | Primary key |
| full_name | User's full name |
| email | Unique email address |
| password | BCrypt hashed password |
| phone | Phone number |
| role | EMPLOYEE, AGENT, ADMIN |
| enabled | Account status |
| created_at | Account creation time |
| updated_at | Last update time |

### Ticket Table

Stores employee support requests.

| Column | Description |
|---|---|
| id | Primary key |
| title | Ticket title |
| description | Issue description |
| status | Current ticket status |
| priority | Ticket priority |
| created_by | Employee reference |
| assigned_to | Assigned agent reference |
| created_at | Ticket creation time |
| updated_at | Last update time |

### Other Application Entities

- **Comment:** Stores ticket conversations.
- **Article:** Stores Knowledge Base content.
- **Incident:** Stores related incident information.

### Entity Relationships

- One user can create multiple tickets.
- One agent can be assigned multiple tickets.
- Each ticket has one creator.
- A ticket can have one assigned agent or remain unassigned.
- A ticket can have multiple comments.

## 11. REST API Documentation

Base URL:

```text
http://localhost:8080
```

All application endpoints are under `/resolveit`.

Protected endpoints require:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

### User Authentication

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/registeruser` | Register user | Public |
| POST | `/login` | User login | Public |

### Account Management

| Method | Endpoint | Description |
|---|---|---|
| GET | `/account/me` | View profile |
| PUT | `/account/me` | Update profile |
| PATCH | `/account/password` | Change password |

### Employee Ticket APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/employee/tickets` | Create ticket |
| GET | `/employee/tickets` | View personal tickets |
| GET | `/employee/tickets/{id}` | View ticket details |
| PUT | `/employee/tickets/{id}` | Update ticket |

### Ticket Comments

| Method | Endpoint | Description |
|---|---|---|
| GET | `/tickets/{id}/comments` | View comments |
| POST | `/tickets/{id}/comments` | Add comment |

### Knowledge Base APIs

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/knowledge?q=` | Search articles | Signed in |
| GET | `/knowledge/{id}` | View article | Signed in |
| POST | `/agent/knowledge` | Create article | Agent, Admin |
| PUT | `/agent/knowledge/{id}` | Update article | Agent, Admin |
| DELETE | `/admin/knowledge/{id}` | Delete article | Admin |

### Agent APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/agent/tickets` | View assigned tickets |
| PATCH | `/agent/tickets/{id}/status` | Update ticket status |
| PATCH | `/agent/availability` | Update availability |

### Admin Ticket APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/admin/tickets` | View all tickets with pagination |
| GET | `/admin/tickets/filter?status=` | Filter tickets |
| PATCH | `/admin/tickets/{id}/assign` | Assign agent |

Pagination parameters:

```text
/admin/tickets?page=0&size=10&sortBy=createdAt&direction=desc
```

### Admin User APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/admin/users?role=` | View users |
| PATCH | `/admin/users/{id}/role` | Update user role |
| PATCH | `/admin/users/{id}/enabled` | Enable or disable user |

### Incident API

| Method | Endpoint | Description |
|---|---|---|
| POST | `/admin/incidents` | Create incident |

### AI APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/employee/ai/screenshot` | Analyze screenshot |
| POST | `/tickets/{id}/ai/summary` | Summarize ticket conversation |
| POST | `/agent/ai/tickets/{id}/reply-draft` | Generate reply draft |
| POST | `/agent/ai/tickets/{id}/article-draft` | Generate article draft |
| POST | `/admin/ai/outages` | Detect related outages |
| POST | `/admin/ai/handover` | Generate shift handover |
| POST | `/admin/ai/tickets/{id}/suggest-agent` | Suggest agent |
| POST | `/admin/ai/ask` | Ask questions about ticket data |

**Note:** The endpoints above reflect the combined application documentation. Check the actual controller mappings in your project before publishing this API list.

## 12. Authentication and Security

ResolveIT uses Spring Security and JSON Web Tokens (JWT).

### Authentication Workflow

1. User registers with their details.
2. Password is hashed using BCrypt.
3. User logs in with email and password.
4. The application validates the credentials.
5. A JWT token is generated after successful login.
6. The client sends the token with protected API requests.
7. The JWT authentication filter validates the token.
8. Role-based authorization determines access.

### Security Features

- BCrypt password hashing.
- JWT-based stateless authentication.
- Role-based access control.
- Account enable/disable functionality.
- Restricted access to ticket information.
- Sensitive data masking.
- AI request limits.
- Protected administrative APIs.

## 13. Exception Handling and Validation

The application uses global exception handling with `@RestControllerAdvice`.

Features include:

- Request validation using Jakarta Bean Validation.
- Duplicate email checking.
- Invalid login credential handling.
- Ticket-not-found handling.
- Appropriate HTTP status codes.
- Structured JSON error responses.

| HTTP Status | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Resource created |
| 400 | Validation error |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Resource not found |
| 409 | Duplicate resource conflict |

Example error response:

```json
{
  "status": 404,
  "message": "Ticket not found",
  "timestamp": "2026-12-06T10:30:00"
}
```

## 14. Installation and Setup

### Prerequisites

- JDK 21 or newer.
- Maven.
- MySQL 8.
- IntelliJ IDEA or another Java IDE.
- Ollama for local AI functionality.
- Postman for API testing.

### Step 1: Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

Open the project folder in IntelliJ IDEA as a Maven project and reload Maven dependencies.

### Step 2: Configure MySQL

Create the database:

```sql
CREATE DATABASE resolveit_db;
```

Configure your database connection in:

`src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/resolveit_db?createDatabaseIfNotExist=true
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Set the environment variables:

```text
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
```

### Step 3: Configure JWT

Generate a secure Base64 secret:

```bash
openssl rand -base64 32
```

Configure:

```properties
jwt.secret=${JWT_SECRET}
jwt.expiration=86400000
```

Set `JWT_SECRET` as an environment variable.

Never commit database passwords or JWT secrets to GitHub.

### Step 4: Configure AI with Ollama

ResolveIT supports local AI through Spring AI and Ollama.

No external API key is needed for this option.

1. Install Ollama from https://ollama.com.
2. Open a terminal.
3. Download the language model:

```bash
ollama pull llama3.2
```

4. Optional: Download a vision model for screenshot analysis:

```bash
ollama pull llava
```

Configure the Ollama model in `application.properties`:

```properties
spring.ai.model.chat=ollama
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=llama3.2
spring.ai.ollama.chat.options.temperature=0.2

ai.vision-model=llava

spring.http.client.read-timeout=180s
```

Make sure the Ollama service is running.

### Alternative: Anthropic Claude

ResolveIT can also be configured to use Anthropic as a cloud AI provider.

Keep only one Spring AI chat starter in `pom.xml`.

Configure:

```properties
spring.ai.model.chat=anthropic
spring.ai.anthropic.api-key=${ANTHROPIC_API_KEY}
spring.ai.anthropic.chat.options.model=claude-sonnet-5-5
spring.ai.anthropic.chat.options.max-tokens=1200
spring.ai.anthropic.chat.options.temperature=0.2

ai.vision-model=claude-sonnet-5-5
spring.ai.retry.max-attempts=2
```

Set your Anthropic API key as the `ANTHROPIC_API_KEY` environment variable.

**Important:** Use the model names and Spring AI properties supported by the dependency versions configured in your project.

Without an AI provider, the application's non-AI features can still work. AI buttons require a configured provider.

### Step 5: Build the Application

```bash
mvn clean install
```

### Step 6: Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or run `ResolveitApplication` from IntelliJ IDEA.

Open the application:

**http://localhost:8080/**

### Step 7: Default Admin Login

On first startup, the application creates a default administrator account.

| Field | Value |
|---|---|
| Email | `admin@resolveit.com` |
| Password | `Admin@123` |

<blockquote>
  **Security warning:** Change the default administrator password immediately after your first login. Do not use the default credentials on a public deployment.
</blockquote>

## 15. How to Use ResolveIT

1. Employees register using the Create an Account option.
2. New accounts receive the Employee role.
3. The administrator promotes selected support staff to Agent.
4. Employees create tickets describing their technical issues.
5. The administrator opens All Tickets and assigns tickets to agents.
6. Agents update ticket status and communicate with employees through comments.
7. Agents resolve issues and can publish solutions to the Help Center.
8. Employees can search the Help Center for solutions to common problems.
9. Administrators can use AI insights to understand ticket trends and support activities.

Users may need to sign out and sign in again after role changes if their interface or token needs refreshing.

## 16. Security Notes

- Passwords are stored as BCrypt hashes.
- JWT signing secrets must remain private.
- Roles are checked against database information on requests.
- Users should only access tickets they are authorized to view.
- Ticket content sent to an AI provider should be treated carefully.
- Sensitive data masking is applied before AI processing.
- The application limits each user to 30 AI calls per hour, according to the current project configuration.
- Use HTTPS in public deployments.
- Keep MySQL and Ollama off the public internet.

## 17. Deployment

The frontend is packaged inside the Spring Boot application.

Build the application:

```bash
mvn clean package -DskipTests
```

Run the generated JAR:

```bash
java -jar target/resolveitapp-1.0.0.jar
```

Configure database credentials, JWT secrets, and any AI provider credentials through environment variables rather than committing them to source control.

For deployment, configure the actual JAR filename and production database settings used by your project.

## 18. Troubleshooting

| Problem | What to Check |
|---|---|
| Blank page | Check the static folder and Spring Security rules for frontend resources |
| Database connection error | Check MySQL status and database credentials |
| Maven dependency error | Reload Maven and try `mvn -U clean compile` |
| Invalid JWT | Check token expiration and JWT configuration |
| AI unavailable | Check whether Ollama is running and the model is downloaded |
| Two chat model error | Keep only one Spring AI chat starter |
| Slow screenshot analysis | Check the vision model and increase the read timeout if needed |
| Application fails to start | Check console logs and run `mvn clean` |

## 19. Future Enhancements

Potential improvements include:

- Email notifications.
- File attachments.
- Forgot password and account recovery.
- Ticket categories.
- SLA and due-date management.
- Advanced dashboard charts.
- Audit logs.
- Automated testing.
- Docker containerization.
- Cloud deployment.
- More Knowledge Base search capabilities.

## 20. Learning Outcomes

This project demonstrates practical experience with:

- Java object-oriented programming.
- Spring Boot application development.
- REST API design.
- Spring Data JPA and Hibernate.
- MySQL database relationships.
- Spring Security.
- JWT authentication.
- BCrypt password hashing.
- Role-based authorization.
- DTO and Mapper patterns.
- Exception handling.
- Input validation.
- Layered architecture.
- Spring AI integration.
- Local LLM execution using Ollama.
- Frontend and backend integration.
- API testing using Postman.

## 21. Conclusion

ResolveIT is an AI-powered IT Helpdesk and Ticket Management System designed to improve how organizations report, assign, track, and resolve technical issues.

By combining Java, Spring Boot, Spring Security, MySQL, and Spring AI, the application demonstrates how modern backend technologies and AI-assisted features can be used to build a practical business application.

The project focuses on security, maintainability, modular architecture, and real-world IT support workflows.

---

**Project Name:** ResolveIT – AI-Powered IT Helpdesk & Ticket Management System

**Backend:** Java | Spring Boot

**Frontend:** HTML | CSS | JavaScript

**Database:** MySQL

**Security:** Spring Security | JWT | BCrypt

**AI Integration:** Spring AI | Ollama | Anthropic (Optional)

**API Testing:** Postman

**Build Tool:** Maven

**Application Status:** Under development / feature integration

## License

Add a license of your choice before distributing this project publicly.