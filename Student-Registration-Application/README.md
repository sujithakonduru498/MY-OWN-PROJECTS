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

## Run locally with Docker Compose

The Compose deployment runs the API gateway and all six Spring Boot services in containers.
Only the gateway publishes a host port (`8080`); backend service ports are reachable by
container name on the Compose network.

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
currently declare persistent database volumes. Prototype data is stored in memory and is
lost whenever a service container restarts or is recreated.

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

To launch all six services, the gateway, and the standalone frontend in separate windows:

```powershell
scripts\run-all.bat
```

Wait for the service windows to finish starting before using the portal. Keep those
windows open while the application is running. To start only one component, run its
individual launcher from `scripts\`: `run-admissions-service.bat`,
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

- Records are stored in process memory and disappear when a service restarts. The maps are
  not safe for multiple replicas. Replace them with service-owned PostgreSQL persistence,
  migrations, and database transactions before real use.
- CORS is restricted to configured frontend origins; it is not authentication. The starter
  still has no authentication or authorization.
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
