
import { useEffect, useState } from 'react';
import api, { getError } from '../api/client';

const empty = {code:'',title:'',objective:'',phase:'II',therapeuticArea:'',status:'PLANNED',startDate:'',endDate:'',targetEnrollment:100, organization:{id:''}};
export default function Studies(){
  const [items,setItems]=useState<any[]>([]); const [orgs,setOrgs]=useState<any[]>([]); const [form,setForm]=useState<any>(empty);
  const [err,setErr]=useState(''); const [msg,setMsg]=useState(''); const [loading,setLoading]=useState(true);
  const load=async()=>{ try{ setLoading(true); const [s,o]=await Promise.all([api.get('/studies'), api.get('/organizations')]); setItems(s.data); setOrgs(o.data);}catch(e){setErr(getError(e));}finally{setLoading(false);} };
  useEffect(()=>{load();},[]);
  const set=(k:string,v:any)=>setForm({...form,[k]:v});
  const submit=async(e:any)=>{ e.preventDefault(); setErr(''); setMsg(''); try{
    const payload={...form, targetEnrollment:Number(form.targetEnrollment), organization: form.organization?.id?{id:Number(form.organization.id)}:null};
    await api.post('/studies', payload); setMsg('Study created.'); setForm(empty); load();
  }catch(e){setErr(getError(e));}};
  return <div>
    <div style={{marginBottom:20}}><div className="section-kicker">Portfolio</div><h2 style={{fontSize:30}}>Clinical Studies</h2><p className="muted">Register and manage trial studies, phases, and enrollment targets.</p></div>
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}
    {msg && <div className="card" style={{padding:12,marginBottom:12,color:'#8af0e6'}}>{msg}</div>}
    <div style={{display:'grid',gridTemplateColumns:'1.4fr 1fr',gap:20}}>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Study Portfolio</div>
        {loading? <p className="muted">Loading...</p> :
        <div style={{overflowX:'auto'}}><table style={{width:'100%',borderCollapse:'collapse',fontSize:14}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Code','Title','Phase','Status','Target'].map(h=><th key={h} style={{padding:'10px 8px',borderBottom:'1px solid var(--line)'}}>{h}</th>)}</tr></thead>
          <tbody>{items.map((s:any)=>(<tr key={s.id}>
            <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)',fontWeight:600}}>{s.code}</td>
            <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}><div>{s.title}</div><div style={{fontSize:12,color:'#9bb5bf'}}>{s.therapeuticArea}</div></td>
            <td style={{padding:'10px 8px'}}>{s.phase}</td>
            <td style={{padding:'10px 8px'}}><span className={`chip ${s.status==='RECRUITING'?'teal':s.status==='ACTIVE'?'blue':s.status==='PLANNED'?'amber':''}`}>{s.status}</span></td>
            <td style={{padding:'10px 8px'}}>{s.targetEnrollment}</td>
          </tr>))}{items.length===0 && <tr><td colSpan={5} style={{padding:16}} className="muted">No studies found.</td></tr>}</tbody>
        </table></div>}
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:14}}>Register New Study</div>
        <form onSubmit={submit} style={{display:'grid',gap:12}}>
          <div><label>Study code</label><input value={form.code} onChange={e=>set('code',e.target.value)} required placeholder="TS-ONC-101"/></div>
          <div><label>Title</label><input value={form.title} onChange={e=>set('title',e.target.value)} required /></div>
          <div><label>Objective</label><textarea value={form.objective} onChange={e=>set('objective',e.target.value)} rows={3}/></div>
          <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
            <div><label>Phase</label><select value={form.phase} onChange={e=>set('phase',e.target.value)}>{['I','II','III','IV'].map(p=><option key={p}>{p}</option>)}</select></div>
            <div><label>Status</label><select value={form.status} onChange={e=>set('status',e.target.value)}>{['PLANNED','RECRUITING','ACTIVE','ON_HOLD','COMPLETED'].map(p=><option key={p}>{p}</option>)}</select></div>
          </div>
          <div><label>Therapeutic area</label><input value={form.therapeuticArea} onChange={e=>set('therapeuticArea',e.target.value)} /></div>
          <div><label>Organization</label><select value={form.organization.id} onChange={e=>set('organization',{id:e.target.value})}><option value="">Select organization</option>{orgs.map((o:any)=><option key={o.id} value={o.id}>{o.name}</option>)}</select></div>
          <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
            <div><label>Start date</label><input type="date" value={form.startDate} onChange={e=>set('startDate',e.target.value)}/></div>
            <div><label>End date</label><input type="date" value={form.endDate} onChange={e=>set('endDate',e.target.value)}/></div>
          </div>
          <div><label>Target enrollment</label><input type="number" value={form.targetEnrollment} onChange={e=>set('targetEnrollment',e.target.value)} min={1}/></div>
          <button className="btn btn-primary" type="submit">Create study</button>
        </form>
      </div>
    </div>
  </div>;
}
