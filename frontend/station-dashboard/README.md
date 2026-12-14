# GeoPathos Station Dashboard

Standalone Next.js app for the station dashboard.

The Master API routes, authentication details, station DTO, sensor fields, status rules, and update interval were not present in this repository. The screen therefore shows unavailable states and does not invent stations or sensor readings. Connect the approved contract before presenting live data.

## Run

```bash
npm install
npm run dev
```

If the patient dashboard is using port 3000, run this app with:

```bash
npm run dev -- -p 3001
```

Open `http://localhost:3001` when using port 3001.
