# School Management Platform

This repository is a runnable **microservice API and web-client starter** based on
[SchoolApplicationSystem-HLD.md](./SchoolApplicationSystem-HLD.md). It includes a static
HTML/CSS/JavaScript demo portal, an API gateway, and six independently runnable Spring Boot
services.

## Project layout

```text
.
├── pom.xml
├── platform-common/                 Shared API error response and validation
├── gateway/                         Port 8080; static client and API reverse proxy
│   └── src/main/resources/static/   index.html, styles.css, app.js
├── services/
│   ├── admissions-service/          Port 8081
│   ├── assessment-service/          Port 8082
│   ├── placement-fee-service/       Port 8083
│   ├── transport-service/           Port 8084
│   ├── academic-service/            Port 8085
│   └── progress-service/            Port 8086
└── requests/
    └── school-api.http              Example end-to-end REST requests
```

Each service owns its controllers, request/response records, and domain logic. The gateway
serves the browser app and forwards `/api/v1` calls to the correct service, so the client
uses same-origin URLs.

## Run locally

Requirements: JDK 21 and Maven 3.9 or newer. Run commands from the project root.

Build all modules:

```powershell
mvn -DskipTests package
```

Start each JAR in a separate terminal from the project root:

```powershell
java -jar services\admissions-service\target\admissions-service-0.1.0-SNAPSHOT.jar
java -jar services\assessment-service\target\assessment-service-0.1.0-SNAPSHOT.jar
java -jar services\placement-fee-service\target\placement-fee-service-0.1.0-SNAPSHOT.jar
java -jar services\transport-service\target\transport-service-0.1.0-SNAPSHOT.jar
java -jar services\academic-service\target\academic-service-0.1.0-SNAPSHOT.jar
java -jar services\progress-service\target\progress-service-0.1.0-SNAPSHOT.jar
java -jar gateway\target\api-gateway-0.1.0-SNAPSHOT.jar
```

Then open `http://localhost:8080`. Use the portal to register a demo student, load exam
slots, book a slot, and evaluate the attempt. Evaluation creates the placement and fee
ledger; the student ID can also be used to explore transport, academic, and progress APIs.
The [REST request collection](./requests/school-api.http) can be used with the VS Code
REST Client extension or adapted to another HTTP client.

The assessment service calls the placement service at
`http://localhost:8083` by default. Override service URLs or ports with environment
variables when running services separately:

| Variable | Default |
|---|---|
| `SERVER_PORT` | Service-specific port shown above |
| `ASSESSMENT_PLACEMENT_SERVICE_URL` | `http://localhost:8083` (assessment service) |
| `GRADE_A_MIN_PERCENT` | `75` |
| `PLACEMENT_CURRENCY` | `INR` |
| `ADMISSIONS_SERVICE_URL` | `http://localhost:8081` (gateway) |
| `ASSESSMENT_SERVICE_URL` | `http://localhost:8082` (gateway) |
| `PLACEMENT_SERVICE_URL` | `http://localhost:8083` (gateway) |
| `TRANSPORT_SERVICE_URL` | `http://localhost:8084` (gateway) |
| `ACADEMIC_SERVICE_URL` | `http://localhost:8085` (gateway) |
| `PROGRESS_SERVICE_URL` | `http://localhost:8086` (gateway) |

In a container deployment, set each URL to the placement service's network hostname as
reachable from the assessment service and gateway respectively.

## View request errors and service logs

- The UI displays validation, network, and API errors in the status message above the tabs.
  Click **View API details** (or open the **API response** tab) to see the HTTP status,
  request JSON, response JSON, and correlation ID.
- The browser's developer tools can provide additional details: press **F12**, inspect the
  **Console** for JavaScript errors, and the **Network** panel for the request URL, payload,
  status, and response. If clicking a tab does nothing, check for a failed `app.js` request
  in Network and perform a hard refresh (**Ctrl+F5**) to reload the versioned static assets.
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

All browser requests go through the gateway at `http://localhost:8080`.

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

- Records are stored in process memory and disappear when a service restarts. The maps are
  not safe for multiple replicas. Replace them with service-owned PostgreSQL persistence,
  migrations, and database transactions before real use.
- Exam-to-placement handoff is synchronous HTTP in this starter, not the asynchronous
  broker/outbox flow shown in the HLD. Add a message broker, transactional outbox, retries,
  and idempotent consumers for production.
- Authentication/authorization, tenant isolation, encryption, audit storage, file storage,
  email/SMS, and geocoding are not implemented. Do not enter real student or guardian data.
- The `75%` Grade A threshold and `INR` currency are demo defaults. Confirm school policies
  and configure versioned rules before deployment.
- Route stops and exam slots are demonstration fixtures. Transport accepts an already chosen
  stop; it does not geocode addresses or calculate walking distance.

This project is a functional API/UI scaffold, not a production-ready student records system.
