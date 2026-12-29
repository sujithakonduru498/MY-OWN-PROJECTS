# School Management Platform

This repository is a runnable **microservice API and web-client starter** based on
[SchoolApplicationSystem-HLD.md](./SchoolApplicationSystem-HLD.md). It includes a standalone
HTML/CSS/JavaScript demo portal, an API gateway, and six independently runnable Spring Boot
services. The [updated design source](./SchoolApplicationSystem-Updated-Design.html) and its
[PDF presentation](./School%20Application%20System%20Design%20Presentation%20-%20Updated.pdf)
describe the separate frontend, gateway CORS policy, and browser request flow.

## Project layout

```text
.
├── pom.xml
├── common-svc/                      Shared API error response and validation
├── FrontEnd/                        Standalone static portal (HTML, CSS, JavaScript)
│   ├── config.js                    API gateway base URL
│   ├── index.html
│   ├── styles.css
│   └── app.js
├── gateway/                         Port 8080; API reverse proxy and CORS policy
├── services/
│   ├── auth-user-service/           Port 8087
│   ├── admissions-service/          Port 8081
│   ├── assessment-service/          Port 8082
│   ├── placement-fee-service/       Port 8083
│   ├── transport-service/           Port 8084
│   ├── academic-service/            Port 8085
│   └── progress-service/            Port 8086
├── scripts/                         Windows build and launch .bat files
└── requests/
    └── school-api.http              Example end-to-end REST requests
```

Each service owns its controllers, request/response records, and domain logic. The frontend
is hosted independently from the gateway. Its JavaScript sends every API request to the
configured gateway base URL; the gateway routes `/api/v1` requests to the correct service.
The browser never calls backend service URLs directly.

## Docker Compose status

`docker-compose.yml` currently describes the gateway and six domain containers, but it does not
yet configure the MySQL server/databases or the auth/user container. The newly persistent domain
services require their MySQL databases at startup, and container `localhost` is not the Windows
host MySQL server. Therefore, use the local-JAR procedure below for the full persistence test.
Do not treat `docker compose up` as a working full-stack deployment until MySQL/auth-user and
container-to-host or Compose-network database configuration are added.

Requirements: Docker Desktop with Compose and an internet connection for the initial Maven
and base-image downloads.

From the project root in PowerShell:

```powershell
docker compose build
docker compose up -d
docker compose ps
```

Wait until the services report `Up`, then verify the gateway:

```powershell
curl.exe http://localhost:8080/api/v1/exams/slots
```

Container-to-container URLs must use Compose service names, not `localhost`. `localhost`
inside a container refers to that container. This repository configures the assessment
service with:

```yaml
ASSESSMENT_PLACEMENT_SERVICE_URL: http://placement-service:8083
```

Gateway upstream URLs use the same Compose-name convention, for example
`http://admissions-service:8081` and `http://assessment-service:8082`. The gateway is
the host-facing entry point at `http://localhost:8080`.

To serve the standalone frontend locally while the Docker services run:

```powershell
cd FrontEnd
python -m http.server 5500
```

Open `http://localhost:5500`. The gateway Compose configuration allows that origin, plus
the default port-3000 frontend origins. If the frontend is hosted at another origin,
update `CORS_ALLOWED_ORIGINS` in `docker-compose.yml` and recreate the gateway:

```powershell
docker compose up -d --force-recreate gateway
```

Useful Compose commands:

```powershell
docker compose logs -f
docker compose logs -f assessment-service placement-service
docker compose restart assessment-service
docker compose down
```

Use `docker compose down -v` only when removing Compose volumes; this project does not
currently declare persistent database volumes.

For a new Docker build after source changes:

```powershell
docker compose build
docker compose up -d --force-recreate
```

For this repository's local Docker deployment, do not use `localhost:8082`,
`localhost:8083`, or another backend service port in frontend or server-to-server
configuration; use the gateway from a browser and Compose service names from containers.

## Run locally with JARs

Requirements: JDK 21 and Maven 3.9 or newer. Run commands from the project root.

Build all module JARs (including the six services and gateway):

```powershell
scripts\build-jars.bat
```

This runs `mvn clean package`. Alternatively, run `mvn clean package` from the project root.

To launch Auth/User, all six domain services, the gateway, and the standalone frontend in
Windows Terminal tabs:

```powershell
scripts\run-all.bat
```

Wait for the services to finish starting before using the portal. Keep their tabs open while
the application is running. `run-all.bat` opens tabs in the most recently used Windows Terminal
window (or opens a Terminal window if needed). To start only one component, run its
individual launcher from `scripts\`: `run-auth-user-service.bat`, `run-admissions-service.bat`,
`run-assessment-service.bat`, `run-placement-fee-service.bat`,
`run-transport-service.bat`, `run-academic-service.bat`, `run-progress-service.bat`,
`run-api-gateway.bat`, or `run-frontend.bat`. Build the JARs first with
`build-jars.bat`; the service launchers report a missing JAR rather than attempting to
build it themselves.

Open `http://localhost:5500`. The frontend defaults to the API gateway at
`http://localhost:8080`, not to an individual microservice. To point it at another gateway,
update `FrontEnd\config.js`. If the frontend uses a different origin, add that exact origin
to the gateway's `CORS_ALLOWED_ORIGINS` comma-separated environment variable. The gateway
defaults to common local development origins (`localhost`/`127.0.0.1` on ports 3000, 5500,
and 5173), allows API methods/headers needed by the UI, and does not allow credentials or
wildcard origins. Keep this list restricted to trusted frontend origins.

Use the portal to register a demo student, load exam
slots, book a slot, and evaluate the attempt. Evaluation creates the placement and fee
ledger; the student ID can also be used to explore transport, academic, and progress APIs.
The [REST request collection](./requests/school-api.http) can be used with the VS Code
REST Client extension or adapted to another HTTP client.

The assessment service calls the placement service at
`http://localhost:8083` by default when JARs run on the same host. Override service URLs
or ports with environment variables when running services separately or in containers:

| Variable | Default |
|---|---|
| `SERVER_PORT` | Service-specific port shown above |
| `ASSESSMENT_PLACEMENT_SERVICE_URL` | `http://localhost:8083` (assessment service) |
| `GRADE_A_MIN_PERCENT` | `75` |
| `PLACEMENT_CURRENCY` | `INR` |
| `ADMISSIONS_SERVICE_URL` | `http://localhost:8081` (gateway upstream) |
| `ASSESSMENT_SERVICE_URL` | `http://localhost:8082` (gateway upstream) |
| `PLACEMENT_SERVICE_URL` | `http://localhost:8083` (gateway upstream) |
| `TRANSPORT_SERVICE_URL` | `http://localhost:8084` (gateway upstream) |
| `ACADEMIC_SERVICE_URL` | `http://localhost:8085` (gateway upstream) |
| `PROGRESS_SERVICE_URL` | `http://localhost:8086` (gateway upstream) |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5500,http://127.0.0.1:5500,http://localhost:3000,http://127.0.0.1:3000,http://localhost:5173,http://127.0.0.1:5173` |

The `*_SERVICE_URL` values are gateway-to-service upstreams; they are not browser endpoints.
In a container deployment, set each URL to the matching service's network hostname. Configure
`CORS_ALLOWED_ORIGINS` with the exact deployed frontend origin(s), without `*`.

## View request errors and service logs

- The UI displays validation, network, and API errors in the status message above the tabs.
  Click **View API details** (or open the **API response** tab) to see the HTTP status,
  request JSON, response JSON, and correlation ID.
- The browser's developer tools can provide additional details: press **F12**, inspect the
  **Console** for JavaScript errors, and the **Network** panel for the request URL, payload,
  status, and response. Browser API URLs should begin with the configured gateway URL and
  `/api/v1/`; service ports must never appear in frontend requests. If a cross-origin request
  is blocked, confirm the frontend origin is in `CORS_ALLOWED_ORIGINS` and restart the gateway.
  If a tab does nothing, check the `FrontEnd\app.js` request and hard-refresh (**Ctrl+F5**).
- Each service logs startup, HTTP method/path/status/duration, validation failures, and
  unexpected exceptions to its terminal and to a service-specific file under `logs\` in the
  directory from which the JAR was started. From the project root, examples are
  `logs\api-gateway.log`, `logs\admissions-service.log`, and
  `logs\assessment-service.log`. Log files roll at 10 MB, retain up to 14 days, and have a
  200 MB total-size cap.
- Requests carry an `X-Correlation-ID` from the browser through the gateway to the backend.
  Find the same ID in the UI's API response and service logs to follow one request across
  the gateway and services. If the header is missing or malformed, the receiving service
  generates a safe ID.
- Request bodies, student names, guardian contact details, and home addresses are not
  written to application logs. Avoid enabling payload logging for student data.

## APIs

All browser requests go through the gateway at `http://localhost:8080` by default. Change
`FrontEnd\config.js` when using a different gateway address.

| Service | API |
|---|---|
| Admissions | `POST /api/v1/admissions/students` (requires `Idempotency-Key`); `GET /api/v1/admissions/students/{studentId}` |
| Assessment | `GET /api/v1/exams/slots`; `POST /api/v1/exams/bookings`; `POST /api/v1/exams/{attemptId}/evaluate` |
| Placement and Fee | `GET /api/v1/enrollments/{studentId}`; `GET /api/v1/fees/ledgers/{studentId}` |
| Transport | `GET /api/v1/transport/stops`; `PUT /api/v1/transport/students/{studentId}/pickup`; `GET /api/v1/transport/students/{studentId}/pickup` |
| Academic Operations | `POST /api/v1/academic/sessions`; `POST /api/v1/academic/homework`; `GET /api/v1/dashboard/monthly?section_id={id}&month=YYYY-MM`; `GET /api/v1/sections/{id}/dashboard?month=YYYY-MM` |
| Progress | `POST /api/v1/students/{studentId}/progress-card/marks`; `POST /api/v1/students/{studentId}/progress-card/notes`; `GET /api/v1/students/{studentId}/progress-card` |

Successful endpoints return JSON domain objects. Validation errors use this shared shape:

```json
{
  "timestamp": "2026-12-12T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "deliveryMode must be ONLINE or OFFLINE",
  "path": "/api/v1/academic/sessions"
}
```

The `id` in `/exams/{attemptId}/evaluate` is the `attemptId` returned by the booking API.

## Important prototype limitations

- Domain API records are persisted to separate service-owned MySQL databases using Flyway,
  JPA repositories, and local transactions. External MySQL is not yet integrated into Docker
  Compose. Backups, restore tests, and production database operations remain outstanding.
- CORS is restricted to configured frontend origins; it is not authentication. The starter
  has demo JWT login, but role and record-level authorization is incomplete.
- Exam-to-placement handoff is synchronous HTTP in this starter, not the asynchronous
  broker/outbox flow shown in the HLD. Add a message broker, transactional outbox, retries,
  and idempotent consumers for production.
- Complete role/record authorization, tenant isolation, encryption, audit storage, file storage,
  email/SMS, and geocoding are not implemented. Do not enter real student or guardian data.
- The `75%` Grade A threshold and `INR` currency are demo defaults. Confirm school policies
  and configure versioned rules before deployment.
- Route stops and exam slots are demonstration fixtures. Transport accepts an already chosen
  stop; it does not geocode addresses or calculate walking distance.

This project is a functional API/UI scaffold, not a production-ready student records system.
Domain data is persisted by the service-owned MySQL databases described below; authentication,
authorization enforcement, and distributed workflow durability remain prototype-level.

## Auth/User/RBAC foundation (MVP)

The `services/auth-user-service` module and all six domain services use service-owned MySQL
databases, Flyway migrations, Spring Data JPA repositories, and local transaction boundaries.
Gateway and `common-svc` remain stateless/shared infrastructure and do not need business tables.

Create the databases and grant the configured application user access. For local JAR execution:

```powershell
scripts\build-jars.bat

$env:MYSQL_URL = "jdbc:mysql://localhost:3306/school_identity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:MYSQL_USERNAME = "school"
$env:MYSQL_PASSWORD = "school"
$env:JWT_SECRET = "replace-with-a-private-secret-at-least-32-characters"
$env:INITIAL_ADMIN_EMAIL = "admin@school.local"
$env:INITIAL_ADMIN_PASSWORD = "ChangeMe123!"

scripts\run-auth-user-service.bat
```

Start the API gateway with the same `JWT_SECRET` and `AUTH_USER_SERVICE_URL=http://localhost:8087`.
The gateway rejects `/api/v1/**` requests without a valid bearer token except
`POST /api/v1/auth/login`.

Login example:

```http
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json

{"email":"admin@school.local","password":"ChangeMe123!"}
```

Use the returned `accessToken` as `Authorization: Bearer <accessToken>`.
Admin-only relationship endpoints are:

- `POST /api/v1/relationships/guardians`
- `GET /api/v1/relationships/guardians`

The auth schema includes users, roles, permissions, user-role mappings, guardian/student links,
and staff/section assignments. Each domain service owns its schema and tables. Gateway JWT
validation forwards trusted identity headers, but independent domain-level authorization and
guardian/student checks remain a follow-up.

The auth/user module now uses Spring Data JPA for login and guardian/student relationships.
Repository interfaces and DAOs are used for persistence; Flyway remains responsible for schema
creation and seed data.

Change the initial password and JWT secret before using the service outside an isolated local
demo. The in-project JWT login is suitable for controlled prototyping, not a complete production
identity system.

### MySQL Workbench and VS Code setup

1. Install/open MySQL 8 locally and start the MySQL80 service.
2. In MySQL Workbench, create the service databases:

```sql
CREATE DATABASE IF NOT EXISTS school_identity CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_admissions CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_assessment CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_placement CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_transport CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_academic CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_progress CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. Create an application login or use an existing development account:

```sql
CREATE USER IF NOT EXISTS 'school'@'localhost' IDENTIFIED BY 'school';
GRANT ALL PRIVILEGES ON school_identity.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_admissions.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_assessment.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_placement.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_transport.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_academic.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_progress.* TO 'school'@'localhost';
FLUSH PRIVILEGES;
```

4. In VS Code, install a MySQL SQLTools driver or a MySQL browsing extension. Configure localhost,
port 3306, database `school_identity`, and the development account. Do not store production
passwords in committed workspace settings.

5. Start each service. Its Flyway migration creates its own schema's tables; JPA validates the
mappings against those tables. Do not manually create application tables.

6. Verify from Workbench or VS Code SQL:

```sql
USE school_identity;
SHOW TABLES;
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
SELECT code FROM roles;
SELECT email, status FROM users;
```

The domain databases and their main tables are:

| Database | Owning service | Tables created by Flyway |
|---|---|---|
| `school_identity` | Auth/User | users, roles, permissions, guardian links, staff assignments |
| `school_admissions` | Admissions | applications, application guardians |
| `school_assessment` | Assessment | slots, bookings, evaluations |
| `school_placement` | Placement/Fee | enrollments, fee ledgers |
| `school_transport` | Transport | route stops, pickup assignments |
| `school_academic` | Academic | class sessions, homework, attachments |
| `school_progress` | Progress | subject marks, faculty notes |

Set the common `MYSQL_USERNAME`/`MYSQL_PASSWORD` plus per-service JDBC URL overrides when needed:
`ADMISSIONS_MYSQL_URL`, `ASSESSMENT_MYSQL_URL`, `PLACEMENT_MYSQL_URL`, `TRANSPORT_MYSQL_URL`,
`ACADEMIC_MYSQL_URL`, and `PROGRESS_MYSQL_URL`. Defaults target the database names in the table.

### Transaction boundaries

Writes in each service are wrapped in local Spring transactions. For example, application and
guardian rows commit or roll back together; enrollment and its fee ledger commit or roll back
together; a mark/note write is atomic within Progress; and slot capacity is locked during booking.
These transactions are confined to one service-owned database. Assessment-to-placement is an HTTP
call between services and is **not** one atomic distributed transaction. An outbox/event workflow
with retries/idempotency is still required for production-grade cross-service reliability.

### Guardian relationship CRUD

Create:

```http
POST http://localhost:8080/api/v1/relationships/guardians
Authorization: Bearer <admin-token>
Content-Type: application/json

{"guardianUserId":"<existing-user-id>","studentId":"student-001","relationship":"PARENT","status":"ACTIVE"}
```

List:

```http
GET http://localhost:8080/api/v1/relationships/guardians
Authorization: Bearer <admin-token>
```

Update:

```http
PUT http://localhost:8080/api/v1/relationships/guardians/<link-id>
Authorization: Bearer <admin-token>
Content-Type: application/json

{"guardianUserId":"<existing-user-id>","studentId":"student-001","relationship":"GUARDIAN","status":"REVOKED"}
```

Delete:

```http
DELETE http://localhost:8080/api/v1/relationships/guardians/<link-id>
Authorization: Bearer <admin-token>
```

The relationship endpoint is ADMIN-gated by the gateway identity headers in this MVP. Domain-level
guardian checks are not yet enforced in admissions/exam services.

## Full local test procedure

The following procedure tests the foundation and existing domain APIs. All domain APIs are
protected by gateway JWT validation. The portal has a login form, keeps the access token in
browser memory for the page session, and adds it to protected API requests. Refreshing the page
requires signing in again.

### 1. Prepare MySQL

Create the databases and a local application user in Workbench (SQL above). The auth database is
`school_identity`; each domain database must also exist before its service starts:

```sql
CREATE DATABASE IF NOT EXISTS school_identity CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_admissions CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_assessment CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_placement CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_transport CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_academic CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_progress CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'school'@'localhost' IDENTIFIED BY 'school';
GRANT ALL PRIVILEGES ON school_identity.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_admissions.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_assessment.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_placement.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_transport.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_academic.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_progress.* TO 'school'@'localhost';
FLUSH PRIVILEGES;
```

If MySQL runs in a container or is accessed under a different host, change the JDBC URL and
database user/host accordingly.

### 2. Build

```powershell
cd D:\Sujitha\MY-OWN-PROJECT\Student-Registration-Application
scripts\build-jars.bat
```

### 3. Start all services locally

The local defaults use `school`/`school` and the database names above. In the repository root:

```powershell
scripts\run-all.bat
```

`run-all.bat` opens one Windows Terminal tab per process. Wait until each service reports startup
success. If using custom credentials/secrets, set the matching environment variables before
launching it.

### 4. Sign in and exercise the portal

Open `http://localhost:5500`, sign in with the configured Auth/User account, and test the
Admissions, Assessment, Transport, Academics, and Progress flows. The frontend calls
`POST /api/v1/auth/login`; after a successful login it attaches the bearer token automatically
to protected API requests. The token is not stored in localStorage or sessionStorage.

### 5. Optional: verify login directly through the API

```powershell
$login = Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8080/api/v1/auth/login `
  -ContentType application/json `
  -Body '{"email":"admin@school.local","password":"ChangeMe123!"}'

$login
$token = $login.accessToken
```

or HTTP:

```http
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json

{"email":"admin@school.local","password":"ChangeMe123!"}
```

Expected: HTTP 200, `accessToken`, `roles: ["ADMIN"]`, and expiry fields.

### 6. Negative JWT test

```powershell
try {
  Invoke-RestMethod -Uri http://localhost:8080/api/v1/admissions/students/not-used
} catch {
  $_.Exception.Response.StatusCode.value__
}
```

Expected: 401.

### 7. Relationship endpoint test

The relationship endpoints are routed to auth/user and require a gateway JWT with the ADMIN
role header:

```powershell
$headers = @{ Authorization = "Bearer $token" }

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8080/api/v1/relationships/guardians `
  -Headers $headers `
  -ContentType application/json `
  -Body '{"guardianUserId":"guardian-user-id","studentId":"student-001","relationship":"PARENT","status":"ACTIVE"}'

Invoke-RestMethod `
  -Uri http://localhost:8080/api/v1/relationships/guardians `
  -Headers $headers
```

The FK for `guardian_user_id` must reference an existing `users.id`. The student ID in this MVP
is not yet an FK to admissions persistence.

### 8. Example existing domain APIs

All domain calls require a valid JWT, for example:

```powershell
$headers = @{ Authorization = "Bearer $token" }

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8080/api/v1/admissions/students `
  -Headers ($headers + @{ "Idempotency-Key" = "test-registration-001" }) `
  -ContentType application/json `
  -Body '{
    "academicYear":"2026-2027",
    "student":{"firstName":"Asha","lastName":"Kumar","dateOfBirth":"2012-05-10"},
    "guardians":[{"name":"Priya Kumar","relationship":"parent","phone":"+91-9999999999","email":"parent@example.com"}]
  }'

Invoke-RestMethod -Uri http://localhost:8080/api/v1/exams/slots -Headers $headers
```

Save the returned student ID and attempt ID for subsequent calls. The exact admissions request
shape should be checked against [AdmissionModels.java](./services/admissions-service/src/main/java/com/school/admissions/AdmissionModels.java).

### 9. End-to-end persistence and local transaction test

Run the following PowerShell sequence after all services are up. The admission request returns a
student ID; exam evaluation calls Placement/Fee and should create enrollment and fee ledger rows.

```powershell
$login = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/v1/auth/login" `
  -ContentType "application/json" `
  -Body '{"email":"admin@school.local","password":"ChangeMe123!"}'
$headers = @{ Authorization = "Bearer $($login.accessToken)" }

$registrationHeaders = @{
  Authorization = "Bearer $($login.accessToken)"
  "Idempotency-Key" = "e2e-registration-001"
}
$registration = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/v1/admissions/students" `
  -Headers $registrationHeaders -ContentType "application/json" `
  -Body '{"academicYear":"2026-2027","student":{"firstName":"Asha","lastName":"Kumar","dateOfBirth":"2012-05-10"},"guardians":[{"name":"Priya Kumar","relationship":"parent","phone":"+91-9999999999","email":"parent@example.com"}]}'
$studentId = $registration.studentId

$slots = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/exams/slots" -Headers $headers
$booking = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/v1/exams/bookings" -Headers $headers `
  -ContentType "application/json" `
  -Body (@{ studentId=$studentId; academicYear="2026-2027"; slotId="SLOT-001" } | ConvertTo-Json)
$attemptId = $booking.attemptId

$evaluation = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/v1/exams/$attemptId/evaluate" -Headers $headers `
  -ContentType "application/json" -Body '{"score":82,"maxScore":100}'

$enrollment = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/enrollments/$studentId" -Headers $headers
$ledger = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/fees/ledgers/$studentId" -Headers $headers

$today = (Get-Date).ToString("yyyy-MM-dd")
$pickup = Invoke-RestMethod -Method Put `
  -Uri "http://localhost:8080/api/v1/transport/students/$studentId/pickup" -Headers $headers `
  -ContentType "application/json" `
  -Body (@{ homeAddress="10 Example Road"; stopId="STOP-001"; effectiveFrom=$today } | ConvertTo-Json)

$sessionBody = @{
  sectionId="SECTION-1"; subject="Mathematics"; teacherId="teacher-001"
  date=$today; startTime="09:00:00"; deliveryMode="OFFLINE"
  classroom="Room 1"; teacherAttendance="PRESENT"
} | ConvertTo-Json
$session = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/v1/academic/sessions" `
  -Headers $headers -ContentType "application/json" -Body $sessionBody

$homeworkBody = @{
  sectionId="SECTION-1"; subject="Mathematics"; title="Practice"
  dueDate=(Get-Date).AddDays(3).ToString("yyyy-MM-dd")
  attachmentLinks=@("https://example.test/worksheet")
} | ConvertTo-Json
$homework = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/v1/academic/homework" `
  -Headers $headers -ContentType "application/json" -Body $homeworkBody

$markBody = @{
  examName="Entrance Test"; academicYear="2026-2027"; subject="Mathematics"
  examDate=$today; marksObtained=82; maxMarks=100
} | ConvertTo-Json
$mark = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/v1/students/$studentId/progress-card/marks" `
  -Headers $headers -ContentType "application/json" -Body $markBody

$noteBody = @{
  examId=$attemptId; subjectId="MAT"; observation="Review fractions"
  actionPlan="Complete the extra practice set"
} | ConvertTo-Json
$note = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/v1/students/$studentId/progress-card/notes" `
  -Headers $headers -ContentType "application/json" -Body $noteBody
```

In Workbench/VS Code, verify records in the owning databases:

```sql
SELECT * FROM school_admissions.admission_applications;
SELECT * FROM school_admissions.application_guardians;
SELECT * FROM school_assessment.exam_slots;
SELECT * FROM school_assessment.exam_bookings;
SELECT * FROM school_assessment.exam_evaluations;
SELECT * FROM school_placement.enrollments;
SELECT * FROM school_placement.fee_ledgers;
SELECT * FROM school_transport.route_stops;
SELECT * FROM school_transport.pickup_assignments;
SELECT * FROM school_academic.class_sessions;
SELECT * FROM school_academic.homework;
SELECT * FROM school_academic.homework_attachments;
SELECT * FROM school_progress.subject_marks;
SELECT * FROM school_progress.faculty_notes;
```

Each schema should have `flyway_schema_history` with a successful V1 row. Restart one service,
query its table again, and confirm the row remains; that verifies persistence rather than memory.
An exception during a service-local transactional write should roll back that service's database
changes. Assessment-to-placement uses HTTP and is not one atomic multi-database transaction;
outbox/retry work remains necessary for production reliability.

The existing APIs do not expose delete operations for every entity; database persistence does not
automatically imply CRUD endpoints. Delete/soft-delete behavior should be added only with a defined
school data-retention policy.

Example assessment booking (replace values):

```http
POST http://localhost:8080/api/v1/exams/bookings
Authorization: Bearer <token>
Content-Type: application/json

{"studentId":"<student-id>","academicYear":"2026-2027","slotId":"SLOT-001"}
```

Example evaluation:

```http
POST http://localhost:8080/api/v1/exams/<attempt-id>/evaluate
Authorization: Bearer <token>
Content-Type: application/json

{"score":82,"maxScore":100}
```

## Known test limitations today

- External MySQL databases are required for all application services and are not in Docker Compose.
- Gateway JWT validation is enabled, but domain-level record/relationship authorization is not complete.
- The frontend stores its access token in memory only, so a page refresh requires signing in again.
- Logout clears the browser token but does not revoke the JWT server-side before expiry.
- Email verification/result notification is not implemented.
- Password reset, MFA, refresh/revocation, and production account recovery are not implemented.
