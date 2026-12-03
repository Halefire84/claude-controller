# CRTC Command Center — Native Android Build Specification

Status: implementation blueprint; Compose shell started in this branch. This document distinguishes implemented foundation from required work. Do not represent planned modules as shipped.

## Product and clients
- Product: CRTC Command Center.
- Native Android: Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coroutines/Flow, ViewModel, OkHttp/Retrofit-compatible API layer.
- Editions: Owner (`ai.crtc.commandcenter.owner`) and Workforce (`ai.crtc.commandcenter.workforce`). Both use one codebase and one backend; role permissions are enforced server-side, never trusted from a flavor flag.
- Shared backend: existing CRTC/STARSHIP task runtime and vault. Do not replace working runtime components.
- Desktop/web: same API, identity, workspace model and policy engine. Android is not a separate source of truth.

## Employee first-run experience
1. Owner creates an invitation from People & Workforce.
2. Employee receives a one-time, expiring invitation link or QR code.
3. App opens the link, validates it with the gateway, and completes account enrollment.
4. Employee signs in with passkey or email plus MFA; password reset and device/session revocation are supported.
5. Server issues short-lived access tokens and rotating refresh sessions bound to device/session records.
6. App loads the employee's workspace, assigned projects, tasks, training and permitted tools.
7. Sign-out/revocation clears local session state; no API key or long-lived bearer secret is embedded in the APK.

No employee should need to configure MCP, SSH, Tailscale, model providers, GitHub tokens or API keys.

## Connectivity — recommended hybrid design
- Android -> HTTPS -> single CRTC API gateway. TLS required; pinning only with a documented rotation/recovery plan.
- Gateway -> existing control plane/job ledger and STARSHIP workers over private network.
- Tailscale is the private transport between owner infrastructure, gateway and workers where appropriate. It is not the employee identity provider and should not be required on employee devices.
- MCP is a server-side tool protocol behind the gateway. The mobile client calls typed CRTC API operations; the gateway maps authorized operations to MCP tools/workflows. Do not expose a general MCP endpoint or raw tool discovery to workforce clients.
- SSH is restricted to owner-operated maintenance/worker administration, not a mobile API and never an employee login path.
- Local Ollama remains private to the workstation/worker network. Never expose port 11434/11435 publicly.
- Cloud model credentials live only in the server-side vault/worker environment. The Android client never receives provider secrets.

## API contract required before live login
Version all routes under `/api/v1`. Minimum endpoints:
- `POST /auth/invitations/accept`
- `POST /auth/sessions` (passkey or MFA-backed flow)
- `POST /auth/sessions/refresh`
- `DELETE /auth/sessions/current`
- `GET /me`
- `GET /workspaces/current`
- `GET /me/permissions`
- `GET /work/items?assigned_to=me`
- `GET /work/items/{id}`
- `POST /work/items/{id}/events` (comment/status transition; policy validated)
- `GET /runs`, `GET /runs/{id}`, `POST /runs/{id}/actions`
- `GET /approvals`, `POST /approvals/{id}/decision`
- `GET /notifications`, `POST /devices/current/push-token`
- `GET /audit/events` (owner/auditor permission only)
- `GET /health/ready` (non-sensitive readiness summary)

All mutating endpoints require authenticated actor, workspace scope, permission check, policy check, idempotency key, audit event and structured response. Never accept actor identity from client-supplied body fields.

## Roles and access
- Owner: workspace administration, invitation, role assignment, integrations, policy, budgets, release approval, secrets references, audit and backup controls.
- Manager: assigned team/workspace operations and approvals explicitly delegated by Owner.
- Workforce: assigned projects/tasks, permitted runbooks, comments, training and own profile.
- Sales: only assigned prospects, approved scripts/pages, CRM records and follow-up tasks.
- Read-only/auditor: scoped evidence and reports.
- Deny by default. Backend RBAC plus resource-level checks. App hides unavailable actions for usability, but hiding is not security.

## Native navigation map
Bottom navigation: Home, Work, Factory, AI, Sites, Team, More.
More: CRM & Sales, Communications, Documents & Knowledge, Finance & Admin, Research & Product Lab, App & Release Studio, Integrations, Analytics, Security & Audit, Settings, Help.
Every module supports Manual / Assisted / Automated modes only where the backend capability exists. No decorative buttons.

## Factory and pipeline controls
- Show worker health, queues, runbooks, schedules, run IDs, step logs, resource usage and last-known heartbeat.
- Actions: Start, Pause, Resume, Retry, Cancel, Dry Run, Approve, Reject. Each action is server-authorized and capability-gated.
- Destructive or external side effects require explicit confirmation and/or approval policy.
- Never provide arbitrary shell execution from mobile. Use named allowlisted operations with typed parameters.
- Every run has durable state, workspace, actor, timestamps, provider/model, policy decision, approval chain, outputs/errors and resumability.

## Security and privacy
- No API keys in app preferences, source, build config or logs.
- Store refresh credentials only using Android Keystore-backed storage; short access-token lifetime.
- Enforce MFA/passkeys, session/device revocation, rate limits, brute-force protection, CSRF protections for web, and secure account recovery.
- Validate every tool input server-side. Retrieved documents/web pages are untrusted data, not instructions.
- Secrets are referenced, not returned to clients.
- Confidential/restricted task classes remain local-only unless an explicit owner policy permits otherwise.
- Audit auth, permission changes, tool invocation, approval, release, integration and data export events.
- Never connect the legacy `crtc-remote` unauthenticated API or its arbitrary shell endpoints.

## Offline and reliability
- Cache only non-sensitive assigned work needed for offline reading.
- Queue safe comments/status drafts for retry; never replay high-impact actions without revalidation.
- Show offline/stale state, last sync, retry and conflict resolution.
- Handle expired session, revoked account, permission change, gateway unavailable and worker unavailable distinctly.

## Build and validation
- JDK 17, Android SDK, Kotlin 2.0.21, Compose BOM 2024.12.01.
- Existing CRTC self-hosted runner only; no paid GitHub-hosted Actions.
- Run: `./gradlew testOwnerDebugUnitTest testWorkforceDebugUnitTest assembleOwnerDebug assembleWorkforceDebug`.
- Add Compose UI tests for onboarding, role-specific navigation, expired session, offline mode, permission denial and action confirmation.
- Add API contract tests and backend RBAC tests before enabling login.
- Debug APKs are internal test artifacts only. Signed release/AAB and Play submission remain separately gated and require explicit approval.

## Current status in this branch
- Implemented: Compose plugin/dependencies, Compose launcher activity, dark CRTC theme, top-level module navigation shell and honest not-connected state.
- Existing: legacy AppCompat job runner screens and legacy direct-provider credential flow.
- Not yet implemented: backend identity/session endpoints, invitation flow, token lifecycle, API client/repository, role enforcement, live pipeline actions, push notifications, complete Compose migration, integration tests, release signing.
- Critical migration: remove the legacy mobile direct Anthropic-key workflow before employee rollout. Do not ship employee credentials or ask staff to enter personal API keys.

## Delivery phases
1. Native shell + design system + navigation (current start).
2. Gateway identity, invitation and sessions; replace legacy API-key login.
3. Workforce Work Desk: assigned work, detail, comments, notifications, training.
4. Owner console: invite/revoke users, role assignment, device sessions and approvals.
5. Factory: run status, logs and safe named actions through API.
6. AI provider selection and task submission through backend policy.
7. Website Studio, CRM/Sales and remaining modules incrementally.
8. Security review, offline tests, accessibility, performance, internal APK rollout, then gated store release.
