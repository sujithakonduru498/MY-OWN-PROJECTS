# Enhancement Roadmap and Azure Deployment Outline

## Current foundation (29 December 2026)

Implemented:

- `services/auth-user-service` Maven module and local JAR.
- Service-owned MySQL schemas and Flyway migrations for Auth/User and six domain services.
- Spring Data JPA entities/repositories and local transactions for domain writes.
- Persistence for admissions, exam booking/evaluation/slots, enrollment/fee ledger, transport,
  academic sessions/homework, progress marks/notes, and auth/guardian relationships.
- Guardian relationship create/list/update/delete endpoints.
- Initial user, role, permission, guardian/student, and staff/section data model.
- BCrypt demo login.
- JWT issuance and gateway validation.
- Gateway forwarding of verified identity headers.
- Frontend login with an in-memory JWT and automatic bearer forwarding for protected API requests.
- Local `run-all.bat` launcher opens service, gateway, and frontend processes in Windows Terminal tabs.
- Initial ADMIN seed.

Not implemented:

- Runtime validation against every newly created domain database is still required on the developer's MySQL instance.
- Independent record-level authorization in existing domain services.
- Role-aware UI navigation and complete RBAC enforcement.
- Parent email verification.
- Exam-result notifications.
- Student paid-fee portal features.
- Accounts fee/reminder workflows.
- Production identity recovery or session revocation.

## Enhancement sequence

### Phase 1: harden identity and relationship authorization

1. Replace relationship admin headers with gateway-verified RBAC/permissions.
2. Add student-user mappings.
3. Add guardian/student active-link checks.
4. Add staff/section assignment checks.
5. Add audit events for login and privileged changes.
6. Add login rate limiting and account lockout.
7. Add role-aware navigation to the frontend.

Acceptance criteria:

- A PARENT cannot access an unrelated student.
- A TEACHER cannot enter marks for an unassigned section.
- A STUDENT cannot access another student's progress.
- Every protected write has an audit trail.

### Phase 2: validate MySQL domain persistence

1. Create each service database and grant the local app user access.
2. Start each service and verify its Flyway migration and JPA validation.
3. Exercise writes/reads and verify rows in each database.
4. Add integration tests using Testcontainers or an ephemeral MySQL.
5. Add needed constraints and concurrency protection based on validation results.

Recommended MySQL logical ownership:

- Auth/User.
- Admissions/Assessment.
- Placement/Fee.
- Academic/Progress.
- Transport.

Assessment-to-placement consistency should remain one placement/fee transaction boundary.

### Phase 3: parent exam-registration verification

1. Create a pending registration.
2. Generate a random, expiring, single-use verification token.
3. Store only a token hash.
4. Send a verification/consent link through an email provider.
5. Confirm guardian identity and consent.
6. Move registration to verified/pending-exam state.
7. Audit verification and cancellation.

Security:

- Short expiry.
- One-time use.
- No user enumeration.
- Explicit consent text.
- CSRF protection for browser consent actions.

### Phase 4: exam-result email

1. Add an exam-result publication state.
2. Build per-parent recipient and result records.
3. Create preview/approval for bulk batches.
4. Add transactional outbox records.
5. Add email worker/retry/dead-letter handling.
6. Store provider message ID and delivery state.
7. Add suppression and bounce handling.

The pass/fail rule must come from versioned school policy, not email-template logic.

### Phase 5: teacher and student flows

1. Teacher assigned-student and assigned-section views.
2. DRAFT/SUBMITTED/PUBLISHED mark workflow.
3. Notes/corrections and correction history.
4. Student own timetable and published marks.
5. Corrections/highlights visible according to publication policy.
6. Student view only after verified paid-fee state.

Paid state should come from reconciled payment provider events or approved manual accounts
entry, not payment redirect alone.

### Phase 6: accounts and reminder dashboards

1. Fee schedules and student assignments.
2. Partial/paid/waived/overdue states.
3. Accounts manual entry and approval.
4. Reminder policy and schedules.
5. Preview/approve reminder batches.
6. Outbox worker and delivery tracking.
7. Admin dashboards for enrollment, attendance, marks, pass percentage, fee paid/pending, and reminders.

## Azure deployment outline

### Azure MVP

- Azure Container Apps or App Service for gateway and selected grouped applications.
- Azure MySQL Flexible Server.
- Azure Container Registry.
- Azure Key Vault.
- Managed identities instead of embedded database passwords where supported.
- Application Insights/OpenTelemetry.
- Azure Communication Services or another approved email provider.
- Private networking/VNet integration where organizational policy requires.

Deploy Auth/User separately. Gateway and auth may be the same Azure resource during a very small
MVP, but keeping their application boundaries and JARs separate is prudent.

Possible MVP grouping:

- Gateway.
- Auth/User.
- Admissions/Assessment/Placement-Fee.
- Academic/Progress.
- Transport.

Do not merge modules only to reduce Azure resource count. Merge deployables if bounded domains
have low independent scaling/security requirements and one team owns them.

### Scaling triggers

Split when one service needs:

- Independent scale or release.
- Independent security/identity management.
- Independent database ownership.
- A distinct reliability target.
- A separate team.

For example, Auth/User should remain separable because it is security-sensitive. Placement/Fee
should remain a transactional boundary even if co-deployed.

## Azure no-email/production caveat

Email and Azure deployment must not use demo SMTP credentials or application secrets in source
control or container environment files. Use Key Vault references or platform secret stores,
managed identity, and provider-specific least privilege.
