# School Management Application — High-Level Design

## Implementation status update — 29 December 2026

The repository now includes a MySQL/Flyway/JPA persistence foundation:

- Seven service-owned MySQL databases on one local MySQL server: Auth/User, Admissions,
  Assessment, Placement/Fee, Transport, Academic, and Progress.
- Flyway-owned DDL and JPA schema validation for each application database.
- JPA entities/repositories and Spring transaction boundaries for service writes.
- In-project JWT login, BCrypt password verification, and gateway JWT validation.
- Admissions application/guardian rows, assessment slots/bookings/evaluations, enrollment/fee
  ledger rows, pickup assignments/stops, academic sessions/homework, progress marks/notes,
  and Auth/User RBAC/relationship data are persisted.

This foundation is an MVP, not a production-ready platform. In particular:

- Gateway and `common-svc` are stateless and do not have business tables.
- Domain services do not yet independently enforce every guardian/student and staff/section relationship.
- The frontend has a demo login and sends its in-memory JWT on protected API calls; production
  identity, logout revocation, and complete record-level authorization remain outstanding.
- Parent email verification and exam-result email are not implemented.
- The accounts/reminder flow is not implemented.
- Password reset, MFA, refresh/revocation, and complete account recovery are not implemented.
- Local transactions apply within one service-owned database. Assessment-to-placement HTTP
  communication is not a distributed ACID transaction; an outbox/event workflow remains needed.

Each database must be created/granted on the MySQL server before its service starts. Local
JAR/external-MySQL setup is the current documented test mode; Docker Compose still needs MySQL
and auth/user/domain database service configuration before it can run the complete persisted stack.

## 1. Purpose and recommendation

This HLD translates the workspace design presentation into a buildable architecture for a
school management platform covering admissions, entrance assessments, placement and fee
ledgers, transport, academic operations, and student progress reporting.

A runnable starter implementation of a standalone web client, API gateway, and six backend services
is provided alongside this document; see [README.md](./README.md) for its structure, APIs,
run instructions, and prototype limitations.

**Feasibility:** Yes. The application can be implemented with HTML, CSS, and JavaScript for
the web clients, and Java with Spring Boot for the backend. Spring Boot services can expose
versioned REST APIs and communicate asynchronously through a message broker.

**Architecture recommendation:** The domains can be deployed as microservices, but the
presentation itself favors clear domain boundaries first and cautions against premature
distributed transactions. Start with a modular Spring Boot application if the initial team,
traffic, and operational maturity are small; keep the modules and APIs separable so they can
be extracted into independently deployable services when scaling or ownership needs justify
it. If microservices are required from the first release, use the service boundaries and
transaction rules below. In either case, keep placement and fee-ledger creation in one
transactional boundary.

The source specifies fee values of `100,000` for Grade A / Section A and `150,000` for
Grade B / Section B. Store these as versioned, configurable rules. Confirm the currency,
taxes, and fee schedule with the school before production; the source does not define them.

## 2. Scope

### In scope

1. Student registration, guardian linking and verification, document validation, and
   duplicate-submission protection.
2. Entrance-exam windows, capacity-controlled booking, hall-ticket notifications, score
   entry, and proficiency evaluation.
3. Rule-based section placement and tuition fee-ledger generation.
4. Fleet, routes, pickup-point assignment, address changes, effective dates, and vehicle
   capacity checks.
5. Monthly class schedules, online/offline delivery, teacher attendance, and
   section-specific homework.
6. Exam marks, progress cards, historical trends, and teacher improvement notes.

### Out of scope or requiring confirmation

- Online fee collection/payment gateway and refunds: the presentation covers fee-ledger
  creation, not payment processing.
- Exact school/tenant model, academic-year rules, retention periods, and regulatory
  jurisdiction.
- Geocoding vendor, messaging provider, traffic/load targets, and recovery objectives.
- Currency and complete fee/tax policy.

## 3. Users and access

| User | Typical capabilities |
|---|---|
| Parent/guardian | Register or view linked students, book exams, view schedules, homework, transport, fees, and progress |
| Student | View own schedule, homework, and progress, subject to school policy |
| Teacher/faculty | Record attendance, publish homework, enter marks, and maintain improvement notes |
| Admissions staff | Review applications, verify guardians/documents, manage exam bookings |
| School administrator | Configure academic years, sections, fee/placement rules, accounts, and reports |
| Transport coordinator/driver | Manage vehicles/routes and view assigned manifests; access only the transport data needed for their role |

Use role-based authorization plus record-level checks so a parent can only access their
linked students and staff can only access their assigned school/sections.

## 4. Proposed technology stack

| Layer | Recommended technology |
|---|---|
| Web | HTML5, CSS, JavaScript; responsive parent, faculty, and admin portals. A JS UI framework is optional, not required by the design. |
| API/backend | Java LTS and Spring Boot; Spring MVC REST APIs, Bean Validation, Spring Security, and Spring Data JPA |
| API edge | API Gateway or ingress for routing, TLS, request limits, and correlation IDs; JWT/OIDC authentication |
| Transactional storage | PostgreSQL (or an equivalent ACID relational database); schema migrations managed with Flyway or Liquibase |
| Events | Kafka or RabbitMQ for domain events and background work; choose one based on operational needs |
| Cache/read optimization | Redis for short-lived dashboard/rule caching; relational read replicas or a projection store for read-heavy reports |
| Files | Private object storage for application documents and homework attachments, with short-lived signed downloads |
| Integrations | Email/SMS provider, geocoding/maps provider, and optional identity provider |
| Operations | Containers, managed database/broker where available, centralized logs/metrics/traces, CI/CD, and secret management |

HTML/JavaScript is the presentation layer; it should call the API gateway and must not
call backend service URLs directly, connect to databases, or hold privileged credentials.
In the starter, the static client lives in `FrontEnd/` and is hosted separately from the
gateway. The frontend's configurable gateway base URL is the only browser API destination.
The gateway applies an exact-origin CORS allowlist to `/api/v1/**`; CORS enables browser
access across origins but is not an authentication or authorization control.

## 5. System architecture

```mermaid
flowchart LR
    P[Parent portal<br/>HTML / CSS / JavaScript]
    T[Faculty portal<br/>HTML / CSS / JavaScript]
    A[Admin console<br/>HTML / CSS / JavaScript]
    CDN[Static hosting / CDN<br/>FrontEnd]
    GW[API Gateway<br/>TLS, JWT validation, rate limits]
    IAM[Identity provider<br/>OIDC / JWT]

    subgraph Core[Spring Boot domain services]
      ADM[Admissions]
      ASM[Assessment]
      PLACE[Placement and Fee]
      TRANS[Transport and Geo]
      ACAD[Academic Operations]
      PROG[Progress and Reporting]
    end

    BUS[(Message broker)]
    NOTIFY[Notification worker]
    READ[Dashboard / reporting read model]
    DB1[(Admissions DB)]
    DB2[(Assessment DB)]
    DB3[(Placement and Fee DB)]
    DB4[(Transport DB)]
    DB5[(Academic DB)]
    DB6[(Progress DB)]
    CACHE[(Redis)]
    FILES[(Private object storage)]
    EXT[Email / SMS / Geocoding providers]

    P --> CDN
    T --> CDN
    A --> CDN
    P -->|/api/v1| GW
    T -->|/api/v1| GW
    A -->|/api/v1| GW
    GW -. token validation .-> IAM
    GW --> ADM
    GW --> ASM
    GW --> PLACE
    GW --> TRANS
    GW --> ACAD
    GW --> PROG

    ADM --- DB1
    ASM --- DB2
    PLACE --- DB3
    TRANS --- DB4
    ACAD --- DB5
    PROG --- DB6

    ADM <--> BUS
    ASM <--> BUS
    PLACE <--> BUS
    TRANS <--> BUS
    ACAD <--> BUS
    PROG <--> BUS
    BUS --> NOTIFY
    BUS --> READ
    NOTIFY --> EXT
    TRANS --> EXT
    READ --> CACHE
    ACAD --> FILES
    ADM --> FILES
```

Static assets are served independently (for example, from a CDN); browser API requests go
directly to the gateway origin and are routed from there to the domain services. For
cross-origin hosting, configure the gateway with the exact trusted frontend origin(s), allow
only the required API methods and headers, and avoid wildcard origins. The starter uses
`CORS_ALLOWED_ORIGINS` for this allowlist; it does not enable credentialed requests.

The diagram shows the target microservice deployment. Each service owns its data and
publishes events rather than allowing other services to write to its database. The source
presentation describes relational referential integrity across the system; in a microservice
deployment, enforce foreign keys within each service database and use stable IDs, APIs, and
events for cross-service relationships. Do not rely on cross-database foreign keys.

### Service responsibilities

| Service | Responsibilities and primary data |
|---|---|
| Admissions | Application lifecycle, student/guardian profiles, verification, documents, student ID, idempotency; `Application`, `Student`, `Guardian` |
| Assessment | Exam windows, capacity reservations, proctor/room assignment, attempts, scores and grade evaluation; `ExamSlot`, `ExamAttempt`, `GradeRule` |
| Placement and Fee | Versioned placement/fee rules, section assignment, enrollment, fee ledger; `Section`, `Enrollment`, `FeeLedger` |
| Transport and Geo | Vehicles, drivers, route stops, student pickup assignments, address history and effective dates; `Vehicle`, `RouteStop`, `StudentTransport` |
| Academic Operations | Class sessions, modality, teacher attendance, homework and attachment metadata; `ClassSession`, `Attendance`, `Homework` |
| Progress and Reporting | Subject marks, progress cards, historical trends, faculty observations/action plans; `ProgressCard`, `SubjectMark`, `FacultyNote` |

Identity and notifications are shared platform capabilities. They need not be separate
business microservices at the beginning.

## 6. Main workflows

### 6.1 Registration through enrollment

```mermaid
sequenceDiagram
    actor Guardian
    participant Web as Web portal
    participant GW as API Gateway
    participant ADM as Admissions
    participant DB as Admissions DB
    participant ASM as Assessment
    participant PLACE as Placement and Fee
    participant BUS as Message broker
    participant N as Notification worker

    Guardian->>Web: Submit student, guardian, academic year
    Web->>GW: POST /api/v1/admissions/students + Idempotency-Key
    GW->>ADM: Authenticated request
    ADM->>DB: Validate and create application/student
    DB-->>ADM: Canonical student_id
    ADM-->>Web: 201 Created + application status
    ADM->>BUS: StudentRegistered
    Guardian->>Web: Select available exam slot
    Web->>GW: POST /api/v1/exams/bookings
    GW->>ASM: Book slot
    ASM->>ASM: Atomically reserve capacity
    ASM-->>Web: Booking confirmation
    ASM->>BUS: ExamSlotBooked
    BUS->>N: Hall-ticket notification
    N-->>Guardian: Email/SMS with exam details
    ASM->>ASM: Record and validate exam score
    ASM->>BUS: ExamEvaluated(student_id, grade_tier)
    BUS->>PLACE: Evaluate placement rule
    PLACE->>PLACE: One DB transaction: assign section + create fee ledger
    PLACE->>BUS: StudentEnrolled
    BUS->>ADM: Update/read enrollment status
```

Application lifecycle follows the source states:
`DRAFT -> SUBMITTED -> EXAM_SCHEDULED -> EVALUATED -> ENROLLED`.
Reject/withdrawal states and permitted state transitions must be defined with the school.
The Admissions service must treat `Idempotency-Key` as unique for the appropriate user and
operation, returning the original result for a retry rather than creating another record.

**Capacity control:** booking must be an atomic conditional update, for example
`UPDATE exam_slot SET booked_count = booked_count + 1 WHERE id = ? AND booked_count < max_capacity`.
Return a conflict when no row is updated. Use a unique constraint to prevent duplicate
bookings for the same student and slot. The exact policy for rescheduling/cancellation must
be agreed before implementation.

**Placement and fee integrity:** the Placement and Fee service performs rule lookup,
section-seat validation, enrollment creation, and fee-ledger creation in one local ACID
transaction. The rule is selected by academic year and grade tier and is versioned so later
changes do not rewrite previously enrolled students' fees. Publish `StudentEnrolled` only
after commit, preferably using a transactional outbox.

### 6.2 Pickup point/address update

```mermaid
flowchart TD
    S[Parent or admin requests pickup/address change] --> AUTH[Authenticate and authorize student access]
    AUTH --> VALID[Validate address, coordinates and effective_from]
    VALID --> GEO[Geocode address if coordinates are not supplied]
    GEO --> MATCH[Find active route stops within configured walking radius]
    MATCH --> SEAT{Vehicle has available seat?}
    SEAT -- No --> ALT[Return alternatives or coordinator review]
    SEAT -- Yes --> TX[Atomically reserve seat and write versioned assignment]
    TX --> DATE{effective_from is today?}
    DATE -- Yes --> APPLY[Update manifest if operationally safe]
    DATE -- No --> SCHEDULE[Keep current assignment until effective date]
    APPLY --> AUDIT[Write audit event and notify driver/coordinator]
    SCHEDULE --> AUDIT
```

Keep historical `student_transport` assignments with `effective_from`, `effective_to`,
and status. Do not mutate an in-progress vehicle manifest; changes should take effect on an
approved future date or after an explicit coordinator override. Protect coordinates and
addresses as sensitive personal data.

### 6.3 Dashboard, homework, and progress reads

```mermaid
flowchart LR
    U[Parent / student / faculty] --> API[Gateway]
    API --> DASH[Dashboard / Progress API]
    DASH --> AUTHZ[Check school, section and student scope]
    AUTHZ --> CACHE{Fresh cached view?}
    CACHE -- Yes --> RESP[Return scoped response]
    CACHE -- No --> PROJ[Read projection / relational read replica]
    PROJ --> RESP
    ACAD[Academic events: session, attendance, homework] --> BUS[Message broker]
    EXAM[Assessment events: marks and evaluation] --> BUS
    NOTES[Faculty notes] --> BUS
    BUS --> PROJ
    BUS --> INVALIDATE[Invalidate affected Redis keys]
```

The dashboard endpoint can return the monthly summary (scheduled class count, online and
offline counts, teacher attendance, chronological session feed) and section-scoped homework.
Progress reads aggregate subject marks, percentages, section benchmarks, historical trends,
and teacher observations/action plans. Read projections and cache entries may be eventually
consistent; explicitly document the freshness target. Do not cache authorization decisions
or serve a result across student/tenant boundaries.

## 7. Data model outline

Use UUIDs (or another immutable, non-sequential public identifier) for externally visible
IDs. Include `school_id` if multi-school tenancy is confirmed.

| Entity | Important fields / relationships |
|---|---|
| Student | `student_id`, school/academic-year references, lifecycle status; linked to guardians |
| Guardian | `guardian_id`, contact details, verification state; access relationship to student |
| Application | `application_id`, `student_id`, target academic year, state, submitted timestamp |
| ExamSlot | `slot_id`, date/time, mode, capacity, booked count, version |
| ExamAttempt | `attempt_id`, student and slot IDs, score, percentage, grade tier, evaluation status |
| PlacementFeeRule | academic year, grade tier, section, fee amount/currency, version and effective dates |
| Enrollment | student, academic year, assigned section, rule version, enrollment status |
| FeeLedger | enrollment, amount, due schedule, balance/status; payment transactions are not defined in source |
| Vehicle / RouteStop | vehicle capacity and driver; ordered stops with coordinates and pickup/drop times |
| StudentTransport | student, stop/vehicle, effective dates, status, address reference/history |
| ClassSession | section, subject/teacher, date/time, `ONLINE`/`OFFLINE`, meeting URL or room |
| Attendance | session and student/faculty attendance state |
| Homework | section, subject, due date, attachment references |
| SubjectMark / FacultyNote | student/exam/subject, marks and max marks; observation and action plan |
| AuditRecord | actor, entity/action, timestamp, correlation ID, before/after change summary |

Use `DECIMAL` for money, not floating-point. Store a currency code once confirmed. Keep
document binaries in private object storage and store metadata/ownership in the relevant
service database.

## 8. API outline

All APIs use `/api/v1`, JSON, standard HTTP status codes, input validation, and a
correlation ID. Require authentication except for any explicitly designed public
application-intake path; protect that path with abuse controls.

| Method and path | Owner | Purpose |
|---|---|---|
| `POST /api/v1/admissions/students` | Admissions | Create or resume an idempotent application; returns `student_id` |
| `GET /api/v1/admissions/students/{id}` | Admissions | Read an authorized application/student summary |
| `GET /api/v1/exams/slots?academicYear=...` | Assessment | List available exam windows |
| `POST /api/v1/exams/bookings` | Assessment | Reserve a slot with capacity guard |
| `POST /api/v1/exams/{id}/evaluate` | Assessment | Record/validate marks and emit evaluation event |
| `GET /api/v1/enrollments/{studentId}` | Placement and Fee | Read enrollment and assigned section |
| `GET /api/v1/fees/ledgers/{studentId}` | Placement and Fee | Read fee ledger (not payment processing) |
| `PUT /api/v1/transport/students/{id}/pickup` | Transport | Request address/pickup change with effective date |
| `GET /api/v1/dashboard/monthly?section_id={id}&month=YYYY-MM` | Academic/read API | Read monthly classes, modality, faculty attendance, homework |
| `GET /api/v1/sections/{id}/dashboard?month=YYYY-MM` | Academic/read API | Compatible section-scoped dashboard route from source |
| `GET /api/v1/students/{id}/progress-card` | Progress | Read authorized progress card and improvement notes |

Use an idempotency key on operations that can be retried, optimistic locking/version
checks for editable rule or slot records, and `409 Conflict` for capacity/state conflicts.
Prefer consistent naming (for example `student_id` in JSON or `studentId`) across the API;
the source uses both path and query parameter styles and should be normalized during API
contract design.

### Example registration request

```json
{
  "academicYear": "2026-2027",
  "student": {
    "firstName": "Example",
    "lastName": "Student",
    "dateOfBirth": "2015-04-12"
  },
  "guardians": [
    {
      "name": "Example Guardian",
      "relationship": "parent",
      "phone": "+0000000000",
      "email": "guardian@example.test"
    }
  ]
}
```

The fields above illustrate a contract shape only; the school must approve required
demographic, consent, document, and validation rules.

## 9. Events and consistency

Suggested events include `StudentRegistered`, `ExamSlotBooked`, `ExamEvaluated`,
`StudentEnrolled`, `PickupAssignmentChanged`, `ClassSessionPublished`,
`TeacherAttendanceRecorded`, `HomeworkPublished`, and `MarksRecorded`.

- Events include event ID, event type/version, timestamp, actor/service, correlation ID,
  and only the identifiers/data needed by consumers. Avoid distributing full student
  records or sensitive data in messages.
- Consumers must be idempotent; broker delivery can be at least once.
- Use an outbox for publishing events caused by database commits. Use retries with
  bounded backoff and a dead-letter queue with operational alerting.
- Cross-service workflows use events and explicit states/sagas where necessary; do not
  attempt a distributed ACID transaction.
- Placement plus fee-ledger creation remains a single local transaction. Dashboard/report
  projections can be eventually consistent.

## 10. Security, privacy, and reliability

- TLS 1.3 at external boundaries where supported; encrypt sensitive storage and backups
  with managed keys. The presentation specifies AES-256 at rest.
- OIDC/JWT authentication, least-privilege RBAC, tenant/school scoping, and per-student
  authorization on every read and write.
- Keep secrets in a managed secret store. Do not put credentials or sensitive student data
  in frontend bundles, URLs, logs, or analytics.
- Validate and scan uploaded documents; use private buckets and short-lived signed URLs.
- Maintain immutable audit records for score edits, fee adjustments, pickup changes, and
  other sensitive mutations, including actor and timestamp. Minimize or redact sensitive
  before/after values according to retention and privacy policy.
- Apply API rate limits, request-size limits, CSRF protection when cookie-based sessions are
  used, secure CORS rules, and abuse controls on public intake endpoints.
- Restrict CORS to known frontend origins and required methods/headers. CORS is a browser
  policy, not a substitute for authentication, authorization, or API-level access controls.
- Back up databases and object metadata; define and test restore procedures, RPO/RTO, and
  retention before launch.
- Use health/readiness endpoints, structured logs, metrics, distributed tracing, alerts,
  and correlation IDs. Monitor booking conflicts, event backlog, notification failures,
  transport capacity, and dashboard latency.
- Redis cache TTL can start at five minutes as in the source; invalidate or update impacted
  keys after homework, attendance, session, or rule changes. Cache is an optimization, not
  the source of truth.

Traffic, availability, latency, data-retention, and disaster-recovery targets are not
quantified in the source; measure expected school size and agree service-level targets
before sizing infrastructure.

## 11. Deployment and scaling

Deploy the web build to static hosting/CDN and the Spring Boot services as containers
behind a gateway/load balancer. Use managed PostgreSQL, Redis, broker, object storage, and
secrets where practical. Separate development, test/staging, and production environments.

The repository's local Docker implementation is provided by `docker-compose.yml`. It
starts the API gateway and six services on an isolated Compose network; the gateway is
published on host port `8080`, while backend ports are not published to the host. Inter-
service addresses use Compose DNS names (for example, `placement-service:8083`) rather
than `localhost`, because `localhost` from a container points to the container itself.
The assessment-to-placement URL is explicitly configured as
`ASSESSMENT_PLACEMENT_SERVICE_URL=http://placement-service:8083`, and gateway upstream
URLs use the matching Compose service names.

For a local Docker deployment:

1. Start Docker Desktop.
2. From the repository root, run `docker compose build` and `docker compose up -d`.
3. Confirm the containers with `docker compose ps`.
4. Verify the gateway with `curl.exe http://localhost:8080/api/v1/exams/slots`.
5. Serve the standalone frontend with `cd FrontEnd && python -m http.server 5500`, then
   open `http://localhost:5500`.

The Compose gateway allows the default frontend origins on ports 3000 and 5500. If the
frontend origin changes, update `CORS_ALLOWED_ORIGINS` in `docker-compose.yml` and
recreate the gateway with `docker compose up -d --force-recreate gateway`. Use
`docker compose logs -f` for troubleshooting and `docker compose down` to stop the stack.
The local Compose configuration has not yet been updated with MySQL/auth-user and does not
currently provide a working persisted full-stack deployment. Local JAR runs use MySQL with
Flyway migrations and service-local transactions. Backups, restore tests, production secret
management, and production-grade resilience remain outstanding.

Scale stateless API instances horizontally. Scale read-heavy dashboards with projections,
indexes, Redis, and read replicas. Scale exam booking and placement carefully around
database transactions and unique constraints rather than relying on cache locks. Use
independent service deployment only when the team can operate service discovery/routing,
monitoring, broker delivery, and schema evolution reliably.

## 12. Delivery sequence

1. **Foundation:** confirm school/tenant model, identity and access policy, academic-year
   rules, fee currency, data retention, and API contracts; establish CI/CD, migrations,
   audit, observability, and environments.
2. **Admissions and assessment:** registration/idempotency, guardian verification,
   documents, exam slots, atomic booking, notifications, and score entry.
3. **Placement and fees:** versioned rules, atomic section plus ledger creation, and
   enrollment visibility.
4. **Transport:** vehicles, routes/stops, geocoding integration, effective-dated pickup
   updates, seat limits, and manifests.
5. **Academic and progress:** class calendar, attendance, homework, marks, improvement
   notes, and scoped dashboards.
6. **Hardening:** security/privacy review, accessibility, load and concurrency testing,
   backup/restore exercise, failure handling, and production rollout.

## 13. Key decisions to confirm

1. Is this for one school or multiple schools/tenants?
2. What are the exact admissions, guardian consent, and student-document requirements?
3. Confirm Grade A/Section A and Grade B/Section B mappings, fee amounts, currency, due
   dates, and whether fee payment is in scope.
4. Define exam rescheduling/cancellation and section-seat capacity rules.
5. Define transport walking radius, geocoding provider, effective-date policy, and
   in-transit change exceptions.
6. Define which dashboard data may be eventually consistent and the acceptable freshness.
7. Provide projected users/peak traffic, uptime, recovery, retention, and audit requirements.
8. Decide whether independent microservice deployment is required on day one; if not, use a
   modular monolith with the same domain boundaries as the lower-risk starting point.

## 14. Source

Based on `School Application System Design Presentation.pdf` in this workspace. This HLD
preserves its six functional domains, workflows, API examples, role boundaries, cache and
encryption guidance, audit requirements, and placement/fee values while making the
microservice data-ownership and transaction boundaries explicit.

## 15. Current starter implementation notes

The web client source is in `FrontEnd/` and is served independently from the gateway. The
current client presents Admissions, Assessment, Transport, Academics, Progress, and API
response as selectable tabs; only the selected panel is shown. Its configurable API base URL
targets the gateway, and all browser requests use `/api/v1/**`; no browser call targets a
service port directly. The gateway applies the configured CORS allowlist to those API routes.
Form validation,
request-in-progress state, successful responses, and API/network failures appear in a
visible status area. The API response panel shows the JSON request/response and correlation
ID. Client-side validation failures are identified as not having sent an API request.

The gateway and backend services log request method, path, status, duration, and
`X-Correlation-ID`. The ID is forwarded from the browser through the gateway to the
downstream service, allowing a request to be followed across logs. Service logs are written
to the console and per-service rolling files under `logs\` when processes are started from
the project root. Request bodies and student/guardian personal data are deliberately not
logged.

For exact build/run commands, browser troubleshooting steps, log file names, and the
prototype limitations, see [README.md](./README.md). These are starter implementation
details; the target architecture in this HLD still describes future capabilities such as
persistent service-owned databases, authentication, and asynchronous event handling.
