 "use client";

import { useEffect, useMemo, useState } from "react";

const API = (process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080").replace(/\/$/, "");
type Patient = { id: number; patientCode: string; fullName: string; age: number | null; sex: string | null; createdAt?: string };
const colors = ["mint","lilac","peach","blue","yellow","rose","green","teal","sky","coral"];
async function getPatients(): Promise<Patient[]> {
  const response = await fetch(`${API}/api/v1/patients/dataset`, { cache: "no-store" });
  if (!response.ok) throw new Error(`Backend returned ${response.status}`);
  return response.json();
}
function PersonIcon() { return <svg aria-hidden="true" width="48" height="48" viewBox="0 0 48 48" fill="none"><circle cx="24" cy="17" r="8" fill="currentColor" opacity=".72"/><path d="M9 43c.8-9 6.5-14 15-14s14.2 5 15 14" fill="currentColor" opacity=".72"/></svg>; }
function SearchIcon() { return <svg aria-hidden="true" width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round"><circle cx="11" cy="11" r="7"/><path d="m20 20-4-4"/></svg>; }
function CloseIcon() { return <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round"><path d="m18 6-12 12M6 6l12 12"/></svg>; }

export default function PatientDashboard() {
  const [patients, setPatients] = useState<Patient[]>([]);
  const [query, setQuery] = useState("");
  const [selected, setSelected] = useState<Patient | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  useEffect(() => {
    let active = true;
    getPatients().then(data => { if (active) setPatients(data); })
      .catch(e => { if (active) setError(e instanceof Error ? e.message : "Unable to load patients"); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);
  const visible = useMemo(() => {
    const q = query.trim().toLowerCase();
    return patients.filter(p => !q || `${p.fullName} ${p.patientCode}`.toLowerCase().includes(q));
  }, [patients, query]);
  useEffect(() => {
    if (!selected) return;
    const onKey = (e: KeyboardEvent) => { if (e.key === "Escape") setSelected(null); };
    document.addEventListener("keydown", onKey);
    document.body.style.overflow = "hidden";
    return () => { document.removeEventListener("keydown", onKey); document.body.style.overflow = ""; };
  }, [selected]);

  return <div className="app-shell">
    <aside className="sidebar">
      <a className="brand-link" href="#top"><img className="brand-logo" src="https://www.geopathos.com/assets/logo.png" alt=""/><div className="brand-text"><h1>Geo<span>Pathos</span></h1><p>Transforming Patient Care with AI</p></div></a>
      <div className="sidebar-label">WORKSPACE</div>
      <a className="sidebar-link" href="#patients" aria-current="page"><span className="sidebar-icon">♙</span>Patients<span className="sidebar-count">{patients.length}</span></a>
      <div className="sidebar-footer"><span className="sidebar-footer-dot"/>Patient identity workspace</div>
    </aside>
    <main className="main-area" id="top">
      <header className="topbar"><div className="breadcrumbs"><span>Workspace</span><span className="crumb-slash">/</span><strong>Patients</strong></div><span className="environment-label"><i/> BACKEND CONNECTED VIEW</span></header>
      <div className="page-content" id="patients">
        <section className="page-heading"><div className="eyebrow">PATIENT CARE</div><h1>Patients<span>.</span></h1><p>Patient identity and basic profile information.</p></section>
        <section className="directory" aria-label="Patient directory">
          <div className="directory-heading"><div><h2>Patient directory <span>{patients.length}</span></h2></div><label className="search-box"><SearchIcon/><input value={query} onChange={e=>setQuery(e.target.value)} placeholder="Search patient ID" aria-label="Search patients"/></label></div>
          {loading ? <div className="empty-state"><h3>Loading patients…</h3><p>Connecting to GeoPathos backend.</p></div>
          : error ? <div className="empty-state"><h3>Backend connection failed</h3><p>{error}. Start Spring Boot and check NEXT_PUBLIC_API_BASE_URL.</p></div>
          : visible.length ? <div className="patient-grid">{visible.map((p,i)=><button className="patient-card" key={p.id} onClick={()=>setSelected(p)}><div className={`patient-avatar ${colors[i%colors.length]}`}><PersonIcon/></div><h3>{p.fullName || `Participant ${p.patientCode}`}</h3><p className="patient-demographic">{p.age == null ? "Age not provided" : `${p.age} years`} <span>·</span> {p.sex || "Gender not provided"}</p><div className="patient-id"><span>Patient ID</span><strong>{p.patientCode}</strong></div></button>)}</div>
          : <div className="empty-state"><SearchIcon/><h3>No patient records found</h3><p>Import the approved CSV dataset and create the participant records in the backend.</p></div>}
        </section>
      </div>
    </main>
    {selected && <div className="modal-backdrop" onMouseDown={e=>{if(e.target===e.currentTarget)setSelected(null);}}><section className="patient-modal" role="dialog" aria-modal="true" aria-labelledby="patient-name"><div className="modal-heading"><div><span className="eyebrow">PATIENT INFORMATION</span><h2 id="patient-name">{selected.fullName}</h2></div><button className="close-button" onClick={()=>setSelected(null)} aria-label="Close"><CloseIcon/></button></div><div className="personal-info"><h3>Identity details</h3><div className="personal-info-grid"><div><span>Full name / label</span><strong>{selected.fullName}</strong></div><div><span>Patient code</span><strong>{selected.patientCode}</strong></div><div><span>Age</span><strong>{selected.age == null ? "Not provided" : `${selected.age} years`}</strong></div><div><span>Gender</span><strong>{selected.sex || "Not provided"}</strong></div></div></div><p className="patient-modal-note">AI monitoring and raw dataset readings are available in the Station Dashboard.</p></section></div>}
  </div>;
}
