# CampusBuddy Web (Vercel-Ready)

A React + Vite + Tailwind CSS web edition of **CampusBuddy — Freshers’ Campus Guide Bot**, ready to deploy directly to **Vercel**.

## Features

- **24/7 Campus Guide Chatbot** with context-aware answers (`branch`, `section`, `Hosteler`/`Day Scholar`), animated quick-reply chips, and mentor escalation (WhatsApp, Email, and local Coordinator queue).
- **Interactive Campus Map, Room Finder & QR Wayfinder** covering academic blocks, labs, hostels, canteens, ATMs, medical room, and step-by-step indoor directions.
- **Onboarding Checklist, Orientation & Academics Hub** with `localStorage` persistence, section timetable highlighting the next class, searchable faculty directory, bus routes, canteen/mess menus, and academic calendar.
- **Clubs, Notices & Lost & Found** with local photo preview uploads and validation.
- **Safety, Health & SOS Hub** with one-tap `tel:` links and counseling contacts.

## Environment Variables

Copy `.env.example` to `.env` if you want to customize escalation contacts (no API keys required):

```bash
cp .env.example .env
```

- `VITE_SUPPORT_EMAIL` — Mentor/helpdesk email address for escalated queries.
- `VITE_SUPPORT_WHATSAPP` — WhatsApp number (digits with country code) for human handoff.

## Run Locally

```bash
npm install
npm run dev
```

Build for production:

```bash
npm run build
npm run preview
```

## Deploy to Vercel

1. Push this repository to GitHub.
2. In **Vercel**, click **Add New → Project** and import your repository.
3. Set **Root Directory** to **`web`**.
4. Framework Preset is auto-detected as **Vite** (`npm run build`, output directory `dist`).
5. Click **Deploy**.
