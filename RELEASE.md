# Release gate | Arvesti trial 0.2

Status: source revision, not production certified. Previous Java image built on the user's computer; this revision has not run there yet. TypeScript compilation, JavaScript syntax and mocked Chromium resident workflow passed. Direct browser navigation is blocked in the authoring environment; mocked DOM checks are not end-to-end. Maven/Docker/PostgreSQL unavailable here. Run actual integration tests and local manual checks before deploying.

## Before a fictional-data demo
- [ ] Start fresh containers, verify `/health`, log in both roles.
- [ ] Edit, withdraw, resubmit; approve and verify resident lock. Check invalid low readings and corrected status. Verify toast disappearance. Confirm Estonian and phone layout.
- [ ] Enter phone/paper readings; add an SMS to the inbox and resolve it; approve and export. Verify CSV contents.
- [ ] Run isolated automated tests; GitHub Actions passes.
- [ ] Deploy private-repo trial, TLS and secure cookies, unique demo passwords. Check both accounts on actual URL. No real names, addresses, phones or readings.

## Before commercial use
- Exact accounting program, redacted import template, accountant acceptance; fixed export version history and period close/reopen with controlled authorization. Historical meter registry, meter replacements and rollover rules, backfill policy.
- Secure user invitations, onboarding/import, role and account administration, password recovery, MFA for managers, login and webhook throttling, request size limits, tenant isolation tests, security review, dependency scanning and remediation.
- Native Estonian and accessibility review with real senior users; keyboard and screen reader checks; decide whether a simpler identity mechanism is needed.
- SMS receiving number and provider-specific authenticated adapter, verified per-company routing, opt-in/privacy/retention, idempotency, monitoring and error handling. No live delivery enabled yet.
- Managed database backups and restore exercise, monitoring, incident plan, data processing agreement, GDPR retention/access/deletion processes and company-owned billing/infrastructure. No guaranteed uptime or absolute security.
- Meter/building registry update/archive and account provisioning; validated billing period deadlines; operational and support agreement with Joonas and client.

The current app intentionally supports reading CRUD with audit-preserving removal, not unrestricted hard deletion. It is not a replacement for all property-management/accounting software. The demo can be reset only when its database contains fictional records.
