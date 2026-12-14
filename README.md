# GeoPathos — Patient + Station Dashboard Demo

This source bundle contains:
- `backend/` — Spring Boot Master API (Java 21, PostgreSQL)
- `frontend/patient-dashboard/` — patient identity directory
- `frontend/station-dashboard/` — CSV import, selected-participant raw data and AI prediction
- `ai-ml/` — supplied FastAPI model and CSV dataset

## Important demo boundaries
- This milestone uses the supplied CSV dataset. It does not connect physical sensors or prove live hardware telemetry.
- The CSV files contain participant codes, six model features, recorded pain labels and pain type. The recorded CSV `pain_scale` is a training label, not a fresh AI prediction.
- The FastAPI model returns a pain scale from 1 to 5. The UI does not convert this into clinical normal/warning/critical categories.
- CSV rows have no observation timestamp. The UI labels the backend receipt time and does not pretend it is a sensor capture time.
- Patient names are demo participant labels when no real patient identity is supplied.

## 1. Database
Create PostgreSQL database `geopathos_db`. Configure environment variables before starting backend:
- `DB_USERNAME` (default `postgres`)
- `DB_PASSWORD` (required; do not commit it)
- Optional `DB_URL` (default `jdbc:postgresql://localhost:5432/geopathos_db`)

In IntelliJ: Run > Edit Configurations > select `GeopathosBackendApplication` > Environment variables. Add `DB_USERNAME=postgres;DB_PASSWORD=YOUR_LOCAL_PASSWORD`.

## 2. Run Python AI service
Open a terminal in `ai-ml/geo_dataset_demo`:
```bash
python -m pip install -r requirements.txt
python -m uvicorn app:app --app-dir demo_processed --port 8000
```
Check `http://localhost:8000/health`. Keep this terminal running.
FastAPI docs: `http://localhost:8000/docs`.

## 3. Run Spring Boot
Open `backend/` in IntelliJ as a Maven project. Use Java 21. Run `GeopathosBackendApplication`.
Backend base URL: `http://localhost:8080`.

## 4. Run both Next.js dashboards
In separate terminals:
```bash
cd frontend/patient-dashboard
npm install
```
Create `.env.local` with:
```env
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```
Then run:
```bash
npm run dev
```
Patient dashboard: `http://localhost:3000`.

For station dashboard, use a second terminal:
```bash
cd frontend/station-dashboard
npm install
```
Create `.env.local` with:
```env
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```
Then run:
```bash
npm run dev -- --port 3001
```
Station dashboard: `http://localhost:3001`.

## 5. Import CSV data
Open Station Dashboard. In **Import approved CSV dataset**, select all ten files from:
`ai-ml/geo_dataset_demo/dataset/`
The filenames are expected to look like `S004_4Hz.csv`. Click Import.
The backend creates clearly labelled DEMO participant records and one DEMO station if they do not already exist. Repeated imports for a participant are skipped to avoid duplicating the dataset.

Expected participant codes in the supplied archive:
`S004, S005, S008, S009, S010, S011, S019, S020, S021, S024`.

## 6. Demo flow
1. Patient Dashboard loads participant identity records from `GET /api/v1/patients/dataset`.
2. Station Dashboard loads the same participant list.
3. Select a participant; the UI requests only that participant's latest stored CSV row.
4. Click **Run AI prediction**. Spring Boot reads the latest persisted row, calls FastAPI `/predict`, saves the result and returns it to the browser.
5. Prediction history is loaded from Spring Boot.

## API routes used by the dashboards
- `GET /api/v1/patients/dataset`
- `POST /api/v1/dataset-import/csv` (multipart field name `files`, multiple files allowed)
- `GET /api/v1/sensor-readings/patient/{patientId}/latest`
- `POST /api/v1/pain-predictions/patient/{patientId}`
- `GET /api/v1/pain-predictions/patient/{patientId}/latest`
- `GET /api/v1/pain-predictions/patient/{patientId}`

## Notes
- If a participant has no imported readings, the Station Dashboard will show an empty state; it will not fabricate readings.
- If the Python service is stopped, raw CSV data remains stored and prediction returns an error. Start Python service and retry.
- Do not use demo model output for diagnosis, triage or treatment decisions.
