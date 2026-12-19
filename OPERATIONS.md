# Local operation

Use fictional records only

## Startup and shutdown

Use `docker compose ps` to check both services and `docker compose logs --tail=80 app` to inspect startup
The host port defaults to 8090 and can be changed with APP_PORT in the local environment file

Use `docker compose stop` to keep the database between runs
Use `docker compose up -d --build` to rebuild after source changes

In demo mode the application synchronizes the two fictional accounts with their configured passwords on startup

## Frontend

Use Node 22 to build the browser code after editing [app.ts](frontend/app.ts)

```sh
npm install --prefix frontend --ignore-scripts
npm run build --prefix frontend
```

Commit the compiled file in src/main/resources/static with the source change
The optional browser test in tests/frontend_smoke.py uses mocked responses

## SMS intake

The optional POST endpoint at `/hooks/sms` accepts a messageId, sender and text
The receiving adapter must validate the provider request before forwarding a message over HTTPS

Configure SMS_COMPANY_ID for one existing company and send a random secret of at least 32 characters matching SMS_WEBHOOK_SECRET in the X-SMS-Secret header
Leave the webhook disabled for ordinary local trials
The inbox checks duplicate message IDs per company and a manager selects the meter

## Before real billing

Agree on a file format with the accountant and verify it with a redacted import
Keep a dated meter register, version each export and define who can reopen a month
Test backup restoration and account recovery
Review tenant isolation, request limits, retention, login protection and secure cookies before exposing the service
