# CRTC Command Center for Android

**CRTC AI's business workspace — Owner and Workforce editions.**

CRTC Command Center is being rebuilt from the existing Claude Controller Android codebase and STARSHIP's deterministic local-first foundation. The product direction is a professional work system: projects, assigned work, AI-assisted document and website production, reusable workflows, team onboarding, and accountable execution.

This repository is the Android client. The authoritative permissions, task state, provider routing, integrations, and audit history belong in the CRTC backend—not in the APK.

## Current implementation status

- Legacy Android job runner and Receptionist Pack remain in the codebase during migration.
- Phase 1 adds two installable product flavors:
  - **CRTC Command Center Owner** — package: `ai.crtc.office.owner`
  - **CRTC Command Center Workforce** — package: `ai.crtc.office.workforce`
- Both flavors share the existing Android source while the navigation, identity, and backend integration are migrated.
- The legacy Android namespace is intentionally retained during this transition.
- The new flavors are not yet approved for employee deployment or store release. Server-side role enforcement and authenticated backend sessions must be completed first.

## Product modules being built

1. **Work Desk** — projects, tasks, assignments, deadlines, activity, and reusable workflows.
2. **AI Workspace** — local Ollama/OpenCode plus authenticated cloud providers selected by deterministic privacy, capability, and cost policy.
3. **Website Studio** — visual editing, reusable brand kits, preview, quality checks, version history, and controlled publishing.
4. **Documents & Agreements** — proposals, contracts, onboarding packs, approvals, and expiry tracking.
5. **People & Training** — employee invitations, role-scoped work, training paths, and acknowledgements.
6. **Operations & Finance Desk** — invoice/payment visibility, expense imports, tax-calendar reminders, and export/reconciliation tools.
7. **Research & Product Lab** — sourced research, product comparisons, build specifications, and experiment tracking.
8. **App & Release Studio** — app inventory, build/test evidence, signing status, release notes, and store workflow gates.

A feature is not complete merely because a screen exists. It must persist data, enforce permissions on the backend, handle errors/offline states, emit audit evidence, and pass automated tests.

## Build both editions

Requires JDK 17 and Android SDK. The CRTC self-hosted Android runner is the intended build environment.

```bash
./gradlew --no-daemon testOwnerDebugUnitTest testWorkforceDebugUnitTest
./gradlew --no-daemon assembleOwnerDebug assembleWorkforceDebug
```

APK outputs:

- `app/build/outputs/apk/owner/debug/`
- `app/build/outputs/apk/workforce/debug/`

CI is configured to use the existing self-hosted Android runner. Normal pushes do not create public releases or submit apps to stores. Store signing, AAB generation, and submission are separate release gates.

## Security direction and current gap

- **Known legacy gap:** the existing Claude Controller stores an Anthropic API key in encrypted Android preferences and calls Anthropic directly from the phone. Encryption at rest is useful, but it is not the target multi-user security model.
- **Required migration:** move provider credentials to the authenticated backend/worker; mobile apps use short-lived scoped sessions with backend-enforced roles.
- Confidential and restricted work stays local unless an explicit, audited policy says otherwise.
- The Ollama service is never exposed directly to the public internet.
- Payments, legal signatures, tax submissions, and store publication require explicit authorization.

## Commercial positioning

CRTC Command Center is intended to be sold as a professional business workspace, with Owner/Workforce seats and hosted, self-hosted, or hybrid deployment options. Pricing will be set only after the first complete workflow is tested with real users and its support and operating costs are measured.

## License

MIT — built by CRTC AI.
