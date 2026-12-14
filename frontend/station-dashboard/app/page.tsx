 "use client";

import { useEffect, useState } from "react";

const API = (process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080").replace(/\/$/, "");
type Patient = { id:number; patientCode:string; fullName:string; age:number|null; sex:string|null };
type Reading = { id:number; patientId:number; stationId:number|null; bvp:number; eda:number; x:number; y:number; z:number; temperature:number; observedAt:string|null; receivedAt:string; source:string; validationStatus:string };
type Prediction = { id:number; patientId:number; painScale:number; modelVersion:string; predictedAt:string };
async function api<T>(path:string, init?:RequestInit):Promise<T>{
  const r=await fetch(`${API}${path}`,{...init,cache:"no-store",headers:{...(init?.headers||{})}});
  if(!r.ok) throw new Error(`${r.status} ${r.statusText}`);
  return r.status===204 ? undefined as T : r.json();
}
function StationIcon(){return <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><rect x="4" y="3" width="16" height="18" rx="2"/><path d="M8 7h8M8 11h8M8 15h2m4 0h2"/></svg>}
function PulseIcon(){return <svg aria-hidden="true" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><path d="M2 12h4l3-8 5 16 3-8h5"/></svg>}
function NoteIcon(){return <svg aria-hidden="true" width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6M8 13h8m-8 4h8"/></svg>}
const metrics:[keyof Reading,string,string][]=[["bvp","BVP","a.u."],["eda","EDA","µS"],["x","X axis","raw counts"],["y","Y axis","raw counts"],["z","Z axis","raw counts"],["temperature","Temperature","°C"]];
const fmt=(v:number|undefined)=>v==null?"—":Number(v).toFixed(2);
export default function StationDashboard(){
 const [patients,setPatients]=useState<Patient[]>([]);
 const [patientId,setPatientId]=useState("");
 const [reading,setReading]=useState<Reading|null>(null);
 const [prediction,setPrediction]=useState<Prediction|null>(null);
 const [loading,setLoading]=useState(true);
 const [busy,setBusy]=useState(false);
 const [uploadBusy,setUploadBusy]=useState(false);
 const [csvFiles,setCsvFiles]=useState<File[]>([]);
 const [error,setError]=useState("");
 const [notice,setNotice]=useState("");
 const [history,setHistory]=useState<Prediction[]>([]);
 const [refreshKey, setRefreshKey] = useState(0);
 useEffect(()=>{api<Patient[]>("/api/v1/patients/dataset").then(ps=>{setPatients(ps);if(ps.length)setPatientId(String(ps[0].id));}).catch(e=>setError(`Cannot load patients: ${e.message}`)).finally(()=>setLoading(false));},[]);
 useEffect(()=>{
  if(!patientId)return;
  let active=true; setReading(null);setPrediction(null);setHistory([]);setNotice("");
  api<Reading>(`/api/v1/sensor-readings/patient/${patientId}/latest`).then(v=>{if(active)setReading(v);}).catch(e=>{if(active)setNotice(e.message.includes("404")?"No imported raw data for this participant yet.":"Could not load raw data.");});
  api<Prediction>(`/api/v1/pain-predictions/patient/${patientId}/latest`).then(v=>{if(active)setPrediction(v);}).catch(()=>{});
  api<Prediction[]>(`/api/v1/pain-predictions/patient/${patientId}`).then(v=>{if(active)setHistory(v);}).catch(()=>{});
  return()=>{active=false;};
 }, [patientId, refreshKey]);
 async function uploadCsv(){
  if(!csvFiles.length)return;
  setUploadBusy(true);setError("");setNotice("");
  try{
   const form=new FormData();csvFiles.forEach(file=>form.append("files",file));
   const response=await fetch(`${API}/api/v1/dataset-import/csv`,{method:"POST",body:form});
   const result=await response.json();
   if(!response.ok)throw new Error(result.message||JSON.stringify(result));
   const refreshed=await api<Patient[]>("/api/v1/patients/dataset");setPatients(refreshed);
   if(refreshed.length&&!patientId)setPatientId(String(refreshed[0].id));
   setNotice(`CSV import completed: ${result.totalImported} rows imported; ${result.skippedFiles} files skipped.`);
   setCsvFiles([]);
   setRefreshKey(prev => prev + 1);
  }catch(e){setError(e instanceof Error?e.message:"CSV import failed.");}
  finally{setUploadBusy(false);}
 }
 async function runPrediction(){
  if(!patientId)return;
  setBusy(true);setError("");
  try{
   const result=await api<Prediction>(`/api/v1/pain-predictions/patient/${patientId}`,{method:"POST"});
   setPrediction(result);setHistory(old=>[result,...old]);setNotice("Prediction generated from the latest stored dataset row.");
  }catch(e){setError(e instanceof Error?e.message:"Prediction failed. Check that the Python ML service is running on port 8000.");}
  finally{setBusy(false);}
 }
 const selected=patients.find(p=>String(p.id)===patientId);
 const sourceLabel=reading?.source==="DATASET_IMPORT"?"CSV DEMO DATA":reading?.source==="POSTMAN_TEST"?"POSTMAN TEST DATA":reading?.source||"NO DATA";
 return <div className="app-shell">
  <aside className="sidebar"><a className="brand-link" href="#top"><img className="brand-logo" src="https://www.geopathos.com/assets/logo.png" alt=""/><div className="brand-text"><h1>Geo<span>Pathos</span></h1><p>Transforming Patient Care with AI</p></div></a><div className="sidebar-label">WORKSPACE</div><a className="sidebar-link" href="#station" aria-current="page"><span className="sidebar-icon"><StationIcon/></span>AI Monitoring</a><div className="sidebar-footer"><span className="sidebar-footer-dot"/>Dataset-based monitoring demo</div></aside>
  <main className="main-area" id="top"><header className="topbar"><div className="breadcrumbs"><span>Workspace</span><span className="crumb-slash">/</span><strong>Station & AI Monitoring</strong></div><span className={`connection-pill ${error?"pending":"configured"}`}><i/>{error?"CHECK CONNECTION":"SPRING BOOT API"}</span></header>
   <div className="page-content">
    <section className="page-heading"><div className="eyebrow">AI-BASED MONITORING</div><h1>Station dashboard<span>.</span></h1><p>Select a participant to view the latest raw CSV values and run the approved AI pain-scale model.</p></section>
    <section className="station-overview" id="station"><div className="section-title"><div><h2>Participant selection</h2><p>Choose a patient/participant for monitoring.</p></div><span className="waiting-tag"><i/>{sourceLabel}</span></div>
     <div className="selector-row"><select value={patientId} onChange={e=>setPatientId(e.target.value)} disabled={loading||!patients.length}><option value="">{loading?"Loading participants…":"Select participant"}</option>{patients.map(p=><option key={p.id} value={p.id}>{p.patientCode} — {p.fullName}</option>)}</select><div className="selected-person"><strong>{selected?.fullName||"No participant selected"}</strong><span>{selected?`${selected.patientCode} · ${selected.age??"Age not provided"} years`:""}</span></div></div>
     <div className="csv-upload"><div><strong>Import approved CSV dataset</strong><small>Files must use names such as S004_4Hz.csv. Import creates DEMO participant and station records when missing.</small></div><input type="file" accept=".csv" multiple onChange={e=>setCsvFiles(Array.from(e.target.files||[]))}/><button className="upload-button" disabled={!csvFiles.length||uploadBusy} onClick={uploadCsv}>{uploadBusy?"Importing…":`Import ${csvFiles.length||""} CSV file(s)`}</button></div>
     <div className="overview-grid"><div className="overview-field"><span>Data source</span><strong>{sourceLabel}</strong><small>Uploaded CSV / stored test data</small></div><div className="overview-field"><span>Record status</span><strong>{reading?"Available":"Unavailable"}</strong><small>{reading?reading.validationStatus:"No reading loaded"}</small></div><div className="overview-field"><span>Received at</span><strong>{reading?new Date(reading.receivedAt).toLocaleString():"—"}</strong><small>Backend receipt time</small></div></div>
    </section>
    <section className="content-card readings-card"><div className="section-title"><div className="title-with-icon"><span className="section-icon"><PulseIcon/></span><div><h2>Most recently received data</h2><p>Most recently received CSV dataset record for the selected participant.</p></div></div></div>
     {reading?<div className="metric-grid">{metrics.map(([key,label,unit])=><div className="metric-card" key={key}><span>{label}</span><strong>{fmt(reading[key] as number)}</strong><small>{unit}</small></div>)}</div>:<div className="empty-state"><div className="empty-icon"><PulseIcon/></div><h3>No raw data available</h3><p>{notice||"Select a participant with imported CSV data."}</p></div>}
     {reading&&<div className="reading-meta"><span>Record #{reading.id}</span><span>Source: {reading.source}</span><span>Observed: {reading.observedAt?new Date(reading.observedAt).toLocaleString():"Not supplied in CSV"}</span></div>}
    </section>
    <section className="prediction-panel"><div className="prediction-heading"><div className="title-with-icon"><span className="section-icon"><NoteIcon/></span><div><h2>AI pain prediction</h2><p>Random Forest model response from the Python service.</p></div></div><button className="predict-button" disabled={!reading||busy} onClick={runPrediction}>{busy?"Running model…":"Run AI prediction"}</button></div>
     {prediction?<div className="prediction-result"><div><span>Predicted pain scale</span><strong>{prediction.painScale}<small> / 5</small></strong></div><div><span>Model</span><strong>{prediction.modelVersion}</strong></div><div><span>Predicted at</span><strong>{new Date(prediction.predictedAt).toLocaleString()}</strong></div></div>:<p className="prediction-empty">No prediction yet. Load a raw record, then select “Run AI prediction”.</p>}
     <p className="clinical-note">Demo / experimental model output only. This is not a clinical diagnosis or triage decision. The supplied model returns a 1–5 pain scale; no normal, warning, or critical medical thresholds are applied here.</p>
     {error&&<p className="error-message">{error}</p>}{notice&&<p className="success-message">{notice}</p>}
    </section>
    {history.length>0&&<section className="content-card history-card"><div className="section-title"><div><h2>Prediction history</h2><p>Saved AI results for this participant.</p></div></div><div className="history-list">{history.slice(0,5).map(p=><div className="history-row" key={p.id}><strong>Pain scale {p.painScale}/5</strong><span>{p.modelVersion}</span><time>{new Date(p.predictedAt).toLocaleString()}</time></div>)}</div></section>}
    <p className="data-policy">This demo uses the supplied CSV dataset. No physical sensor or live hardware connection is represented. Raw data is stored in Spring Boot before the model is called.</p>
   </div>
  </main>
 </div>;
}
