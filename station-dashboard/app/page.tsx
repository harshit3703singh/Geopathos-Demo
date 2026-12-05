function StationIcon() {
  return <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><rect x="4" y="3" width="16" height="18" rx="2"/><path d="M8 7h8M8 11h8M8 15h2m4 0h2M9 21v-3h6v3"/></svg>;
}

function PulseIcon() {
  return <svg aria-hidden="true" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M2 12h4l3-8 5 16 3-8h5"/></svg>;
}

function NoteIcon() {
  return <svg aria-hidden="true" width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6M8 13h8m-8 4h8"/></svg>;
}

function ClockIcon() {
  return <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>;
}

export default function StationDashboard() {
  const hasApiConfiguration = Boolean(
    process.env.MASTER_API_BASE_URL && process.env.MASTER_API_STATIONS_PATH,
  );

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <a className="brand-link" href="#top" aria-label="GeoPathos station dashboard">
          <img className="brand-logo" src="https://www.geopathos.com/assets/logo.png" alt="" />
          <div className="brand-text"><h1>Geo<span>Pathos</span></h1><p>Transforming Patient Care with AI</p></div>
        </a>
        <div className="sidebar-label">WORKSPACE</div>
        <a className="sidebar-link" href="#station" aria-current="page">
          <span className="sidebar-icon"><StationIcon /></span>Stations
        </a>
        <div className="sidebar-footer"><span className="sidebar-footer-dot" />Station monitoring</div>
      </aside>

      <main className="main-area" id="top">
        <header className="topbar">
          <div className="breadcrumbs"><span>Workspace</span><span className="crumb-slash">/</span><strong>Stations</strong></div>
          <span className={`connection-pill ${hasApiConfiguration ? "configured" : "pending"}`}><i />{hasApiConfiguration ? "CONTRACT MAPPING PENDING" : "MASTER API NOT CONFIGURED"}</span>
        </header>

        <div className="page-content">
          <section className="page-heading">
            <div className="eyebrow">RAW SENSOR MONITORING</div>
            <h1>Station dashboard<span>.</span></h1>
            <p>Station identity, sensor readings, and monitoring notes from the Master API.</p>
          </section>

          <section className="station-overview" id="station" aria-labelledby="station-title">
            <div className="section-title"><div><h2 id="station-title">Station overview</h2><p>Identity and status are shown when returned by the backend.</p></div><span className="waiting-tag"><i /> Waiting for API data</span></div>
            <div className="overview-grid">
              <div className="overview-field"><span>Station identity</span><strong>Not available</strong><small>No station record has been received.</small></div>
              <div className="overview-field"><span>Station status</span><strong>Unavailable</strong><small>Status will come from the Master API.</small></div>
              <div className="overview-field"><span>Last successful update</span><strong>—</strong><small><ClockIcon /> No successful update yet</small></div>
            </div>
          </section>

          <section className="data-grid" aria-label="Station readings and notes">
            <article className="content-card readings-card">
              <div className="section-title"><div className="title-with-icon"><span className="section-icon"><PulseIcon /></span><div><h2>Sensor readings</h2><p>Raw parameters, units, status, and observed time.</p></div></div></div>
              <div className="empty-state"><div className="empty-icon"><PulseIcon /></div><h3>No sensor data available</h3><p>Readings will appear here when the approved Master API station response is connected.</p></div>
            </article>

            <article className="content-card notes-card">
              <div className="section-title"><div className="title-with-icon"><span className="section-icon"><NoteIcon /></span><div><h2>Monitoring notes</h2><p>Backend notes or alerts, with severity and time.</p></div></div></div>
              <div className="empty-state"><div className="empty-icon note-empty"><NoteIcon /></div><h3>No notes available</h3><p>Notes and alerts will be listed here when provided by the Master API.</p></div>
            </article>
          </section>

          <section className="freshness-card" aria-label="Data freshness">
            <div className="freshness-icon"><ClockIcon /></div>
            <div><strong>Data freshness</strong><p>{hasApiConfiguration ? "API settings found; endpoint and response mapping still need backend confirmation." : "Not connected. Add the backend-confirmed API settings when they are available."}</p></div>
            <span className="freshness-state"><i /> NOT CONNECTED</span>
          </section>

          <p className="data-policy">This screen does not display sample sensor values or assign medical status colors. Only backend-provided fields and approved status rules will be shown.</p>
        </div>
      </main>
    </div>
  );
}
