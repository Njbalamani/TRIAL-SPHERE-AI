
import { useEffect, useState } from 'react';
import api, { getError } from '../api/client';

export default function Safety(){
  const [aes,setAes]=useState<any[]>([]); const [devs,setDevs]=useState<any[]>([]); const [studies,setStudies]=useState<any[]>([]); const [participants,setParticipants]=useState<any[]>([]); const [sites,setSites]=useState<any[]>([]);
  const [aeForm,setAeForm]=useState({severity:'MILD',status:'OPEN',description:'',onsetDate:'',reportedBy:'Coordinator',study:{id:''},participant:{id:''}});
  const [devForm,setDevForm]=useState({category:'Visit Window',description:'',severity:'MINOR',status:'OPEN',occurredDate:'',reportedBy:'Monitor',study:{id:''},site:{id:''}});
  const [err,setErr]=useState(''); const [msg,setMsg]=useState('');
  const load=async()=>{ try{ const [a,d,s,p,si]=await Promise.all([api.get('/safety/adverse-events'),api.get('/safety/deviations'),api.get('/studies'),api.get('/participants'),api.get('/sites')]); setAes(a.data); setDevs(d.data); setStudies(s.data); setParticipants(p.data); setSites(si.data);}catch(e){setErr(getError(e));}};
  useEffect(()=>{load();},[]);
  const createAe=async(e:any)=>{e.preventDefault(); setErr(''); setMsg(''); try{ await api.post('/safety/adverse-events',{...aeForm, study:{id:Number(aeForm.study.id)}, participant:{id:Number(aeForm.participant.id)}}); setMsg('Adverse event recorded for review.'); load(); }catch(e){setErr(getError(e));}};
  const createDev=async(e:any)=>{e.preventDefault(); setErr(''); setMsg(''); try{ await api.post('/safety/deviations',{...devForm, study:{id:Number(devForm.study.id)}, site: devForm.site.id?{id:Number(devForm.site.id)}:null}); setMsg('Protocol deviation recorded.'); load(); }catch(e){setErr(getError(e));}};
  const updateAe=async(id:number,status:string)=>{ try{ const item=aes.find(x=>x.id===id); await api.put(`/safety/adverse-events/${id}`,{...item,status}); load(); }catch(e){setErr(getError(e));}};
  return <div>
    <div style={{marginBottom:20}}><div className="section-kicker">Safety & Compliance</div><h2 style={{fontSize:30}}>Safety Events and Deviations</h2><p className="muted">Record and route safety events for qualified review. This module supports operational tracking and does not provide clinical decisions.</p></div>
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}
    {msg && <div className="card" style={{padding:12,marginBottom:12,color:'#8af0e6'}}>{msg}</div>}
    <div className="grid-2" style={{marginBottom:20}}>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Adverse Events</div>
        <div style={{overflowX:'auto'}}><table style={{width:'100%',borderCollapse:'collapse',fontSize:13}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Study','Participant','Severity','Status','Action'].map(h=><th key={h} style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>{h}</th>)}</tr></thead>
          <tbody>{aes.map((a:any)=>(<tr key={a.id}>
            <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}>{a.study?.code}</td>
            <td style={{padding:'10px 8px'}}>{a.participant?.participantCode}</td>
            <td style={{padding:'10px 8px'}}><span className={`chip ${a.severity==='SEVERE'?'rose':a.severity==='MODERATE'?'amber':'blue'}`}>{a.severity}</span></td>
            <td style={{padding:'10px 8px'}}><span className={`chip ${a.status==='RESOLVED'?'teal':'amber'}`}>{a.status}</span></td>
            <td style={{padding:'10px 8px'}}><select value={a.status} onChange={e=>updateAe(a.id,e.target.value)} style={{padding:'6px 8px',fontSize:12}}>{['OPEN','UNDER_REVIEW','RESOLVED'].map(s=><option key={s}>{s}</option>)}</select></td>
          </tr>))}{aes.length===0 && <tr><td colSpan={5} className="muted" style={{padding:12}}>No adverse events.</td></tr>}</tbody>
        </table></div>
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Record Adverse Event</div>
        <form onSubmit={createAe} style={{display:'grid',gap:10}}>
          <div><label>Study</label><select value={aeForm.study.id} onChange={e=>setAeForm({...aeForm,study:{id:e.target.value}})} required><option value="">Select study</option>{studies.map((s:any)=><option key={s.id} value={s.id}>{s.code}</option>)}</select></div>
          <div><label>Participant</label><select value={aeForm.participant.id} onChange={e=>setAeForm({...aeForm,participant:{id:e.target.value}})} required><option value="">Select participant</option>{participants.map((p:any)=><option key={p.id} value={p.id}>{p.participantCode}</option>)}</select></div>
          <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
            <div><label>Severity</label><select value={aeForm.severity} onChange={e=>setAeForm({...aeForm,severity:e.target.value})}>{['MILD','MODERATE','SEVERE'].map(s=><option key={s}>{s}</option>)}</select></div>
            <div><label>Onset date</label><input type="date" value={aeForm.onsetDate} onChange={e=>setAeForm({...aeForm,onsetDate:e.target.value})}/></div>
          </div>
          <div><label>Description</label><textarea rows={3} value={aeForm.description} onChange={e=>setAeForm({...aeForm,description:e.target.value})} required placeholder="Factual operational description (demo/synthetic)"/></div>
          <button className="btn btn-primary" type="submit">Record event</button>
        </form>
      </div>
    </div>
    <div className="grid-2">
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Protocol Deviations</div>
        <div style={{overflowX:'auto'}}><table style={{width:'100%',borderCollapse:'collapse',fontSize:13}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Study','Category','Severity','Status','Date'].map(h=><th key={h} style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>{h}</th>)}</tr></thead>
          <tbody>{devs.map((d:any)=>(<tr key={d.id}>
            <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}>{d.study?.code}</td>
            <td style={{padding:'10px 8px'}}>{d.category}</td>
            <td style={{padding:'10px 8px'}}><span className={`chip ${d.severity==='MAJOR'?'rose':'amber'}`}>{d.severity}</span></td>
            <td style={{padding:'10px 8px'}}><span className={`chip ${d.status==='CLOSED'?'teal':'blue'}`}>{d.status}</span></td>
            <td style={{padding:'10px 8px'}}>{d.occurredDate||'-'}</td>
          </tr>))}{devs.length===0 && <tr><td colSpan={5} className="muted" style={{padding:12}}>No deviations.</td></tr>}</tbody>
        </table></div>
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Record Protocol Deviation</div>
        <form onSubmit={createDev} style={{display:'grid',gap:10}}>
          <div><label>Study</label><select value={devForm.study.id} onChange={e=>setDevForm({...devForm,study:{id:e.target.value}})} required><option value="">Select study</option>{studies.map((s:any)=><option key={s.id} value={s.id}>{s.code}</option>)}</select></div>
          <div><label>Site</label><select value={devForm.site.id} onChange={e=>setDevForm({...devForm,site:{id:e.target.value}})}><option value="">Select site</option>{sites.map((s:any)=><option key={s.id} value={s.id}>{s.name}</option>)}</select></div>
          <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
            <div><label>Category</label><input value={devForm.category} onChange={e=>setDevForm({...devForm,category:e.target.value})}/></div>
            <div><label>Severity</label><select value={devForm.severity} onChange={e=>setDevForm({...devForm,severity:e.target.value})}><option>MINOR</option><option>MAJOR</option></select></div>
          </div>
          <div><label>Occurred date</label><input type="date" value={devForm.occurredDate} onChange={e=>setDevForm({...devForm,occurredDate:e.target.value})}/></div>
          <div><label>Description</label><textarea rows={3} value={devForm.description} onChange={e=>setDevForm({...devForm,description:e.target.value})} required/></div>
          <button className="btn btn-primary" type="submit">Record deviation</button>
        </form>
      </div>
    </div>
  </div>;
}
