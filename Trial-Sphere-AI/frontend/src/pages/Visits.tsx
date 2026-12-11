
import { useEffect, useState } from 'react';
import api, { getError } from '../api/client';

export default function Visits(){
  const [visits,setVisits]=useState<any[]>([]); const [studies,setStudies]=useState<any[]>([]); const [participants,setParticipants]=useState<any[]>([]);
  const [form,setForm]=useState({visitName:'Week 4 Follow-up',scheduledDate:'',status:'SCHEDULED',notes:'',study:{id:''},participant:{id:''}});
  const [err,setErr]=useState(''); const [msg,setMsg]=useState('');
  const [obsForm,setObsForm]=useState({visitId:'',observationType:'Blood Pressure (systolic)',valueText:'',unit:'mmHg',recordedBy:'Coordinator',recordDate:''});
  const [obs,setObs]=useState<any[]>([]);
  const load=async()=>{ try{ const [v,s,p,o]=await Promise.all([api.get('/visits'),api.get('/studies'),api.get('/participants'),api.get('/observations')]); setVisits(v.data); setStudies(s.data); setParticipants(p.data); setObs(o.data);}catch(e){setErr(getError(e));}};
  useEffect(()=>{load();},[]);
  const create=async(e:any)=>{e.preventDefault(); setErr(''); setMsg(''); try{ await api.post('/visits',{...form, study:{id:Number(form.study.id)}, participant:{id:Number(form.participant.id)}}); setMsg('Visit scheduled.'); load(); }catch(e){setErr(getError(e));}};
  const mark=(id:number,status:string)=>async()=>{ try{ await api.put(`/visits/${id}`,{status}); setMsg('Visit updated.'); load(); }catch(e){setErr(getError(e));}};
  const addObs=async(e:any)=>{e.preventDefault(); setErr(''); setMsg(''); try{ await api.post('/observations',{...obsForm, visit:{id:Number(obsForm.visitId)}}); setMsg('Observation recorded.'); setObsForm({...obsForm,valueText:''}); load(); }catch(e){setErr(getError(e));}};
  return <div>
    <div style={{marginBottom:20}}><div className="section-kicker">Operations</div><h2 style={{fontSize:30}}>Study Visits & Observations</h2><p className="muted">Schedule visits, track completion, and record research observations.</p></div>
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}
    {msg && <div className="card" style={{padding:12,marginBottom:12,color:'#8af0e6'}}>{msg}</div>}
    <div style={{display:'grid',gridTemplateColumns:'1.5fr 1fr',gap:20, marginBottom:20}}>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Visit Schedule</div>
        <div style={{overflowX:'auto'}}><table style={{width:'100%',borderCollapse:'collapse',fontSize:14}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Visit','Participant','Study','Date','Status','Action'].map(h=><th key={h} style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>{h}</th>)}</tr></thead>
          <tbody>{visits.map((v:any)=>(<tr key={v.id}>
            <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)',fontWeight:600}}>{v.visitName}</td>
            <td style={{padding:'10px 8px'}}>{v.participant?.participantCode}</td>
            <td style={{padding:'10px 8px'}}>{v.study?.code}</td>
            <td style={{padding:'10px 8px'}}>{v.scheduledDate||'-'}</td>
            <td style={{padding:'10px 8px'}}><span className={`chip ${v.status==='COMPLETED'?'teal':v.status==='SCHEDULED'?'blue':v.status==='MISSED'?'rose':'amber'}`}>{v.status}</span></td>
            <td style={{padding:'10px 8px'}}>{v.status!=='COMPLETED' && <button className="btn btn-ghost btn-sm" onClick={mark(v.id,'COMPLETED')}>Mark done</button>}</td>
          </tr>))}{visits.length===0 && <tr><td colSpan={6} className="muted" style={{padding:12}}>No visits.</td></tr>}</tbody>
        </table></div>
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Schedule Visit</div>
        <form onSubmit={create} style={{display:'grid',gap:10}}>
          <div><label>Visit name</label><input value={form.visitName} onChange={e=>setForm({...form,visitName:e.target.value})} required/></div>
          <div><label>Study</label><select value={form.study.id} onChange={e=>setForm({...form,study:{id:e.target.value}})} required><option value="">Select study</option>{studies.map((s:any)=><option key={s.id} value={s.id}>{s.code}</option>)}</select></div>
          <div><label>Participant</label><select value={form.participant.id} onChange={e=>setForm({...form,participant:{id:e.target.value}})} required><option value="">Select participant</option>{participants.map((p:any)=><option key={p.id} value={p.id}>{p.participantCode} ({p.study?.code})</option>)}</select></div>
          <div><label>Scheduled date</label><input type="date" value={form.scheduledDate} onChange={e=>setForm({...form,scheduledDate:e.target.value})} required/></div>
          <div><label>Notes</label><input value={form.notes} onChange={e=>setForm({...form,notes:e.target.value})}/></div>
          <button className="btn btn-primary" type="submit">Schedule visit</button>
        </form>
      </div>
    </div>
    <div style={{display:'grid',gridTemplateColumns:'1.5fr 1fr',gap:20}}>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Research Observations</div>
        <div style={{overflowX:'auto'}}><table style={{width:'100%',borderCollapse:'collapse',fontSize:14}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Visit ID','Type','Value','Unit','Flag'].map(h=><th key={h} style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>{h}</th>)}</tr></thead>
          <tbody>{obs.map((o:any)=>(<tr key={o.id}>
            <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}>{o.visit?.id}</td>
            <td style={{padding:'10px 8px'}}>{o.observationType}</td>
            <td style={{padding:'10px 8px',fontWeight:600}}>{o.valueText}</td>
            <td style={{padding:'10px 8px'}}>{o.unit}</td>
            <td style={{padding:'10px 8px'}}>{o.flagged ? <span className="chip rose">FLAGGED</span> : <span className="chip teal">OK</span>}</td>
          </tr>))}{obs.length===0 && <tr><td colSpan={5} className="muted" style={{padding:12}}>No observations.</td></tr>}</tbody>
        </table></div>
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Record Observation</div>
        <form onSubmit={addObs} style={{display:'grid',gap:10}}>
          <div><label>Visit</label><select value={obsForm.visitId} onChange={e=>setObsForm({...obsForm,visitId:e.target.value})} required><option value="">Select visit</option>{visits.map((v:any)=><option key={v.id} value={v.id}>#{v.id} - {v.visitName} ({v.participant?.participantCode})</option>)}</select></div>
          <div><label>Observation type</label><input value={obsForm.observationType} onChange={e=>setObsForm({...obsForm,observationType:e.target.value})} required/></div>
          <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
            <div><label>Value</label><input value={obsForm.valueText} onChange={e=>setObsForm({...obsForm,valueText:e.target.value})} required placeholder="e.g. 120"/></div>
            <div><label>Unit</label><input value={obsForm.unit} onChange={e=>setObsForm({...obsForm,unit:e.target.value})}/></div>
          </div>
          <div><label>Recorded by</label><input value={obsForm.recordedBy} onChange={e=>setObsForm({...obsForm,recordedBy:e.target.value})}/></div>
          <button className="btn btn-primary" type="submit">Save observation</button>
          <p className="muted" style={{fontSize:12}}>Rule-based quality flagging runs on save (demo range checks). No clinical interpretation.</p>
        </form>
      </div>
    </div>
  </div>;
}
