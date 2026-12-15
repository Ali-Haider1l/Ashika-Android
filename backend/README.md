# Ashika TV backend

This repository now includes serverless API endpoints under `relay/api` and a Supabase schema.

## Deploy

1. Create a Supabase project and run `backend/supabase/schema.sql`.
2. Deploy the `relay` directory as a Vercel project (Root Directory: `relay`).
3. Set these Vercel environment variables:
   - `SUPABASE_URL`
   - `SUPABASE_SERVICE_ROLE_KEY` (server-side only; never put this in the APK)
   - `ASHIKA_ADMIN_API_KEY` (at least 32 random characters)
   - `APP_CORS_ORIGIN` (the exact app/admin web origin when applicable)
   - `FOOTBALL_API_BASE_URL`, `FOOTBALL_API_KEY`, optional `FOOTBALL_API_HOST`
   - `CRICKET_API_BASE_URL`, `CRICKET_API_KEY`, optional `CRICKET_API_HOST`
   - `RELAY_API_KEY` (at least 32 random characters) and `RELAY_ALLOWED_HOSTS` (comma-separated exact hostnames)
4. Deploy and test `/api/catalog`, `/api/admin`, and `/api/sports`.

## API

- `GET /api/catalog`: active channels, published sports events and public settings.
- `POST /api/admin`: create a channel, event, EPG programme or setting. JSON: `{ "table": "channels", "data": { ... } }`.
- `PATCH /api/admin`: update a record. JSON: `{ "table": "channels", "id": "uuid", "data": { ... } }`.
- `DELETE /api/admin`: delete a record. JSON: `{ "table": "channels", "id": "uuid" }`.
- `GET /api/sports?sport=football&route=/fixtures&date=YYYY-MM-DD`: provider proxy. Configure the provider base URL and key server-side. Cricket uses the corresponding cricket provider route.

The sports proxy deliberately accepts only a constrained relative provider route and never exposes provider API keys to the Android client. Provider-specific routes/response fields depend on the API subscription you configure.

## Security and rights

- Keep Supabase service-role credentials and provider API keys only in Vercel environment variables.
- Keep the admin API key private; rotate it if exposed.
- Add only channel streams you own or are authorized to distribute.
- This backend does not host video, scrape apps, bypass DRM, or grant rights to third-party broadcasts.
- The relay remains host-allowlisted and is not a general-purpose public proxy.
