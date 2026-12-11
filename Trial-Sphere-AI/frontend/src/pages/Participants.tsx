
import { useEffect, useState } from 'react';
import api, { getError } from '../api/client';

export default function Participants(){
  const [items,setItems]=useState<any[]>([]); const [studies,setStudies]=useState<any[]>([]); const [sites,setSites]=useState<any[]>([]);
  const [form,setForm]=useState({participantCode:'',age:40,sex:'F',status:'SCREENING',study:{id:''},site:{id:''}});
  const [selected,setSelected]=useState<any>(null); const [consents,setConsents]=useState<any[]>([]); const [elig,setElig]=useState<any[]>([]);
  const [consentForm,setConsentForm]=useState({consentType:'Informed Consent',status:'OBTAINED',consentDate:'',version:'1.0',notes:''});
  const [eligForm,setEligForm]=useState({eligible:true,criteriaSummary:'Meets inclusion criteria (demo).',assessedBy:'Coordinator',assessmentDate:''});
  const [err,setErr]=useState(''); const [msg,setMsg]=useState('');
  const load=async()=>{ try{ const [p,s,si]=await Promise.all([api.get('/participants'),api.get('/studies'),api.get('/sites')]); setItems(p.data); setStudies(s.data); setSites(si.data);}catch(e){setErr(getError(e));}};
  useEffect(()=>{load();},[]);
  const create=async(e:any)=>{e.preventDefault(); setErr(''); setMsg(''); try{ await api.post('/participants',{...form, age:Number(form.age), study:{id:Number(form.study.id)}, site: form.site.id?{id:Number(form.site.id)}:null}); setMsg('Participant registered.'); setForm({participantCode:'',age:40,sex:'F',status:'SCREENING',study:{id:''},site:{id:''}}); load(); }catch(e){setErr(getError(e));}};
  const open=async(p:any)=>{ setSelected(p); try{ const [c,el]=await Promise.all([api.get(`/participants/${p.id}/consents`), api.get(`/participants/${p.id}/eligibility`)]); setConsents(c.data); setElig(el.data);}catch(e){setErr(getError(e));}};
  const addConsent=async(e:any)=>{e.preventDefault(); if(!selected) return; try{ await api.post(`/participants/${selected.id}/consents`, consentForm); setMsg('Consent recorded.'); open(selected);}catch(e){setErr(getError(e));}};
  const addElig=async(e:any)=>{e.preventDefault(); if(!selected) return; try{ await api.post(`/participants/${selected.id}/eligibility`, {...eligForm, eligible: String(eligForm.eligible)==='true'}); setMsg('Eligibility recorded.'); open(selected);}catch(e){setErr(getError(e));}};
  const updateStatus=async(id:number,status:string)=>{ try{ await api.patch(`/participants/${id}/status`,{status}); load(); if(selected?.id===id) setSelected({...selected,status}); setMsg('Status updated.'); }catch(e){setErr(getError(e));}};
  return <div>
    <div style={{marginBottom:20}}><div className="section-kicker">Enrollment</div><h2 style={{fontSize:30}}>Participants</h2><p className="muted">Manage de-identified participant records, consent, and eligibility. Use synthetic/demo data only.</p></div>
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}
    {msg && <div className="card" style={{padding:12,marginBottom:12,color:'#8af0e6'}}>{msg}</div>}
    <div style={{display:'grid',gridTemplateColumns:'1.5fr 1fr',gap:20}}>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Participant Registry (De-identified)</div>
        <div style={{overflowX:'auto'}}><table style={{width:'100%',borderCollapse:'collapse',fontSize:14}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Code','Study','Site','Status','Action'].map(h=><th key={h} style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>{h}</th>)}</tr></thead>
          <tbody>{items.map((p:any)=>(<tr key={p.id} style={{cursor:'pointer',background:selected?.id===p.id?'rgba(79,209,197,0.06)':'transparent'}} onClick={()=>open(p)}>
            <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)',fontWeight:600}}>{p.participantCode}</td>
            <td style={{padding:'10px 8px'}}>{p.study?.code}</td><td style={{padding:'10px 8px'}}>{p.site?.name||'-'}</td>
            <td style={{padding:'10px 8px'}}><span className={`chip ${p.status==='ENROLLED'||p.status==='ACTIVE'?'teal':p.status==='SCREENING'?'amber':p.status==='WITHDRAWN'?'rose':''}`}>{p.status}</span></td>
            <td style={{padding:'10px 8px'}}><select value={p.status} onClick={e=>e.stopPropagation()} onChange={e=>{e.stopPropagation(); updateStatus(p.id,e.target.value);}} style={{padding:'6px 8px',fontSize:12,width:130}}>
              {['SCREENING','ENROLLED','ACTIVE','COMPLETED','WITHDRAWN'].map(s=><option key={s}>{s}</option>)}</select></td>
          </tr>))}{items.length===0 && <tr><td colSpan={5} className="muted" style={{padding:12}}>No participants.</td></tr>}</tbody>
        </table></div>
      </div>
      <div style={{display:'flex',flexDirection:'column',gap:20}}>
        <div className="card" style={{padding:20}}>
          <div style={{fontWeight:600,marginBottom:12}}>Register Participant</div>
          <form onSubmit={create} style={{display:'grid',gap:10}}>
            <div><label>Participant code (de-identified)</label><input value={form.participantCode} onChange={e=>setForm({...form,participantCode:e.target.value})} placeholder="TS101-001" required/></div>
            <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
              <div><label>Age</label><input type="number" value={form.age} onChange={e=>setForm({...form,age:Number(e.target.value)})}/></div>
              <div><label>Sex</label><select value={form.sex} onChange={e=>setForm({...form,sex:e.target.value})}><option>F</option><option>M</option><option>Other</option></select></div>
            </div>
            <div><label>Study</label><select value={form.study.id} onChange={e=>setForm({...form,study:{id:e.target.value}})} required><option value="">Select study</option>{studies.map((s:any)=><option key={s.id} value={s.id}>{s.code} - {s.title}</option>)}</select></div>
            <div><label>Site</label><select value={form.site.id} onChange={e=>setForm({...form,site:{id:e.target.value}})}><option value="">Select site</option>{sites.map((s:any)=><option key={s.id} value={s.id}>{s.name}</option>)}</select></div>
            <div><label>Status</label><select value={form.status} onChange={e=>setForm({...form,status:e.target.value})}>{['SCREENING','ENROLLED','ACTIVE'].map(s=><option key={s}>{s}</option>)}</select></div>
            <button className="btn btn-primary" type="submit">Register participant</button>
          </form>
        </div>
        <div className="card" style={{padding:20}}>
          <div style={{fontWeight:600,marginBottom:10}}>Consent & Eligibility {selected?`- ${selected.participantCode}`:''}</div>
          {!selected && <p className="muted" style={{fontSize:13}}>Select a participant to manage consent and eligibility.</p>}
          {selected && <>
            <div style={{marginBottom:12}}>
              <div style={{fontSize:12,color:'#9bb5bf',marginBottom:6}}>Consent records</div>
              {consents.map((c:any)=><div key={c.id} style={{padding:'8px 0',borderBottom:'1px solid rgba(140,200,210,0.06)',fontSize:13}}><span style={{color:'#e8f3f5'}}>{c.consentType}</span> <span className={`chip ${c.status==='OBTAINED'?'teal':'amber'}`} style={{marginLeft:8}}>{c.status}</span> <span className="muted" style={{marginLeft:8}}>{c.consentDate||''}</span></div>)}
              {consents.length===0 && <div className="muted" style={{fontSize:13}}>No consent records.</div>}
              <form onSubmit={addConsent} style={{display:'grid',gap:8,marginTop:10}}>
                <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:8}}>
                  <input placeholder="Consent type" value={consentForm.consentType} onChange={e=>setConsentForm({...consentForm,consentType:e.target.value})}/>
                  <select value={consentForm.status} onChange={e=>setConsentForm({...consentForm,status:e.target.value})}><option>OBTAINED</option><option>PENDING</option><option>WITHDRAWN</option></select>
                </div>
                <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:8}}>
                  <input type="date" value={consentForm.consentDate} onChange={e=>setConsentForm({...consentForm,consentDate:e.target.value})}/>
                  <input placeholder="Version" value={consentForm.version} onChange={e=>setConsentForm({...consentForm,version:e.target.value})}/>
                </div>
                <button className="btn btn-ghost btn-sm" type="submit">Add consent record</button>
              </form>
            </div>
            <div>
              <div style={{fontSize:12,color:'#9bb5bf',marginBottom:6}}>Eligibility assessments</div>
              {elig.map((e:any)=><div key={e.id} style={{padding:'8px 0',borderBottom:'1px solid rgba(140,200,210,0.06)',fontSize:13}}><span className={`chip ${e.eligible?'teal':'rose'}`}>{e.eligible?'ELIGIBLE':'NOT ELIGIBLE'}</span> <span className="muted" style={{marginLeft:8}}>{e.criteriaSummary}</span></div>)}
              {elig.length===0 && <div className="muted" style={{fontSize:13}}>No eligibility assessments.</div>}
              <form onSubmit={addElig} style={{display:'grid',gap:8,marginTop:10}}>
                <select value={String(eligForm.eligible)} onChange={e=>setEligForm({...eligForm,eligible:e.target.value==='true'})}><option value="true">Eligible</option><option value="false">Not eligible</option></select>
                <input placeholder="Criteria summary" value={eligForm.criteriaSummary} onChange={e=>setEligForm({...eligForm,criteriaSummary:e.target.value})}/>
                <button className="btn btn-ghost btn-sm" type="submit">Add assessment</button>
              </form>
            </div>
          </>}
        </div>
      </div>
    </div>
  </div>;
}
