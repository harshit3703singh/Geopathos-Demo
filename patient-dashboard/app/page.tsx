"use client";

import { useEffect, useMemo, useState } from "react";

type Patient = {
  id: string;
  name: string;
  age: number;
  gender: string;
  dateOfBirth: string;
  color: string;
};

const patients: Patient[] = [
  { id: "GP-1001", name: "Aarav Mehta", age: 34, gender: "Male", dateOfBirth: "18 February 1992", color: "mint" },
  { id: "GP-1002", name: "Diya Sharma", age: 28, gender: "Female", dateOfBirth: "06 July 1998", color: "lilac" },
  { id: "GP-1003", name: "Kabir Khanna", age: 47, gender: "Male", dateOfBirth: "21 November 1979", color: "peach" },
  { id: "GP-1004", name: "Ananya Iyer", age: 52, gender: "Female", dateOfBirth: "13 March 1974", color: "blue" },
  { id: "GP-1005", name: "Reyansh Kapoor", age: 19, gender: "Male", dateOfBirth: "02 May 2007", color: "yellow" },
  { id: "GP-1006", name: "Saanvi Rao", age: 63, gender: "Female", dateOfBirth: "27 August 1963", color: "rose" },
  { id: "GP-1007", name: "Arjun Malhotra", age: 41, gender: "Male", dateOfBirth: "11 January 1985", color: "green" },
  { id: "GP-1008", name: "Meera Nair", age: 31, gender: "Female", dateOfBirth: "30 September 1995", color: "teal" },
  { id: "GP-1009", name: "Vivaan Joshi", age: 56, gender: "Male", dateOfBirth: "09 April 1970", color: "sky" },
  { id: "GP-1010", name: "Aadhya Verma", age: 25, gender: "Female", dateOfBirth: "15 June 2001", color: "coral" },
];

function PersonIcon({ size = 48 }: { size?: number }) {
  return (
    <svg aria-hidden="true" width={size} height={size} viewBox="0 0 48 48" fill="none">
      <circle cx="24" cy="17" r="8" fill="currentColor" opacity=".72" />
      <path d="M9 43c.8-9 6.5-14 15-14s14.2 5 15 14" fill="currentColor" opacity=".72" />
    </svg>
  );
}

function SearchIcon() {
  return <svg aria-hidden="true" width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round"><circle cx="11" cy="11" r="7"/><path d="m20 20-4-4"/></svg>;
}

function CloseIcon() {
  return <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round"><path d="m18 6-12 12M6 6l12 12"/></svg>;
}

export default function PatientDashboard() {
  const [query, setQuery] = useState("");
  const [selectedPatient, setSelectedPatient] = useState<Patient | null>(null);

  const visiblePatients = useMemo(() => {
    const search = query.trim().toLowerCase();
    if (!search) return patients;
    return patients.filter((patient) => `${patient.name} ${patient.id}`.toLowerCase().includes(search));
  }, [query]);

  useEffect(() => {
    if (!selectedPatient) return;
    const closeOnEscape = (event: KeyboardEvent) => {
      if (event.key === "Escape") setSelectedPatient(null);
    };
    document.addEventListener("keydown", closeOnEscape);
    document.body.style.overflow = "hidden";
    return () => {
      document.removeEventListener("keydown", closeOnEscape);
      document.body.style.overflow = "";
    };
  }, [selectedPatient]);

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <a className="brand-link" href="#top" aria-label="GeoPathos patients">
          <img className="brand-logo" src="https://www.geopathos.com/assets/logo.png" alt="" />
          <div className="brand-text"><h1>Geo<span>Pathos</span></h1><p>Transforming Patient Care with AI</p></div>
        </a>
        <div className="sidebar-label">WORKSPACE</div>
        <a className="sidebar-link" href="#patients" aria-current="page">
          <span className="sidebar-icon" aria-hidden="true"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d="M16 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="10" cy="7" r="4"/><path d="M20 21v-2a4 4 0 0 0-3-3.9M16 3.1a4 4 0 0 1 0 7.8"/></svg></span>Patients
          <span className="sidebar-count">10</span>
        </a>
        <div className="sidebar-footer"><span className="sidebar-footer-dot"/>Patient care workspace</div>
      </aside>

      <main className="main-area" id="top">
        <header className="topbar">
          <div className="breadcrumbs"><span>Workspace</span><span className="crumb-slash">/</span><strong>Patients</strong></div>
        </header>

        <div className="page-content" id="patients">
          <section className="page-heading">
            <div className="eyebrow">PATIENT CARE</div>
            <h1>Patients<span>.</span></h1>
            <p>Browse patient profiles and personal information.</p>
          </section>

          <section className="directory" aria-label="Patient directory">
            <div className="directory-heading">
              <div><h2>Patient directory <span>{visiblePatients.length}</span></h2></div>
              <label className="search-box"><SearchIcon/><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search patients" aria-label="Search patients"/></label>
            </div>

            {visiblePatients.length ? <div className="patient-grid">{visiblePatients.map((patient) => (
              <button className="patient-card" key={patient.id} onClick={() => setSelectedPatient(patient)} aria-label={`View ${patient.name}'s personal information`}>
                <div className={`patient-avatar ${patient.color}`}><PersonIcon/></div>
                <h3>{patient.name}</h3>
                <p className="patient-demographic">{patient.age} years <span>·</span> {patient.gender}</p>
                <div className="patient-id"><span>Patient ID</span><strong>{patient.id}</strong></div>
              </button>
            ))}</div> : <div className="empty-state"><SearchIcon/><h3>No patients found</h3><p>Try searching with a different name or patient ID.</p></div>}
          </section>
        </div>
      </main>

      {selectedPatient && <div className="modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget) setSelectedPatient(null); }}>
        <section className="patient-modal" role="dialog" aria-modal="true" aria-labelledby="patient-name">
          <div className="modal-heading">
            <div><span className="eyebrow">PATIENT INFORMATION</span><h2 id="patient-name">{selectedPatient.name}</h2></div>
            <button className="close-button" onClick={() => setSelectedPatient(null)} aria-label="Close patient information"><CloseIcon/></button>
          </div>
          <div className="personal-info">
            <h3>Personal information</h3>
            <div className="personal-info-grid">
              <div><span>Full name</span><strong>{selectedPatient.name}</strong></div>
              <div><span>Patient ID</span><strong>{selectedPatient.id}</strong></div>
              <div><span>Age</span><strong>{selectedPatient.age} years</strong></div>
              <div><span>Gender</span><strong>{selectedPatient.gender}</strong></div>
              <div><span>Date of birth</span><strong>{selectedPatient.dateOfBirth}</strong></div>
            </div>
          </div>
        </section>
      </div>}
    </div>
  );
}
