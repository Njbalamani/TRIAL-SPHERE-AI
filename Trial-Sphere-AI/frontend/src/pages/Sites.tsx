
import { useEffect, useState } from 'react';
import api, { getError } from '../api/client';

export default function Sites(){
  const [sites,setSites]=useState<any[]>([]); const [orgs,setOrgs]=useState<any[]>([]); const [invs,setInvs]=useState<any[]>([]);
  const [siteForm,setSiteForm]=useState({name:'',city:'',country:'',contactEmail:'',status:'PENDING',organization:{id:''}});
  const [invForm,setInvForm]=useState({fullName:'',email:'',specialty:'',role:'Principal Investigator',status:'ACTIVE',site:{id:''}});
  const [err,setErr]=useState(''); const [msg,setMsg]=useState('');
  const load=async()=>{ try{ const [s,o,i]=await Promise.all([api.get('/sites'),api.get('/organizations'),api.get('/investigators')]); setSites(s.data); setOrgs(o.data); setInvs(i.data);}catch(e){setErr(getError(e));}};
  useEffect(()=>{load();},[]);
  const createSite=async(e:any)=>{e.preventDefault(); setErr(''); setMsg(''); try{ await api.post('/sites',{...siteForm, organization: siteForm.organization.id?{id:Number(siteForm.organization.id)}:null}); setMsg('Site created.'); setSiteForm({name:'',city:'',country:'',contactEmail:'',status:'PENDING',organization:{id:''}}); load(); }catch(e){setErr(getError(e));}};
  const createInv=async(e:any)=>{e.preventDefault(); setErr(''); setMsg(''); try{ await api.post('/investigators',{...invForm, site: invForm.site.id?{id:Number(invForm.site.id)}:null}); setMsg('Investigator added.'); setInvForm({fullName:'',email:'',specialty:'',role:'Principal Investigator',status:'ACTIVE',site:{id:''}}); load(); }catch(e){setErr(getError(e));}};
  return <div>
    <div style={{marginBottom:20}}><div className="section-kicker">Network</div><h2 style={{fontSize:30}}>Research Sites & Investigators</h2><p className="muted">Manage site activation and investigator assignments.</p></div>
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}
    {msg && <div className="card" style={{padding:12,marginBottom:12,color:'#8af0e6'}}>{msg}</div>}
    <div className="grid-2" style={{marginBottom:20}}>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Sites</div>
        <table style={{width:'100%',borderCollapse:'collapse',fontSize:14}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}><th style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>Name</th><th style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>Location</th><th style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>Status</th></tr></thead>
          <tbody>{sites.map((s:any)=>(<tr key={s.id}><td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}><div style={{fontWeight:600}}>{s.name}</div><div style={{fontSize:12,color:'#9bb5bf'}}>{s.organization?.name}</div></td><td style={{padding:'10px 8px'}}>{s.city}{s.city&&s.country?', ':''}{s.country}</td><td style={{padding:'10px 8px'}}><span className={`chip ${s.status==='ACTIVE'?'teal':s.status==='PENDING'?'amber':''}`}>{s.status}</span></td></tr>))}
          {sites.length===0 && <tr><td colSpan={3} className="muted" style={{padding:12}}>No sites.</td></tr>}</tbody>
        </table>
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Add Site</div>
        <form onSubmit={createSite} style={{display:'grid',gap:10}}>
          <div><label>Site name</label><input value={siteForm.name} onChange={e=>setSiteForm({...siteForm,name:e.target.value})} required/></div>
          <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
            <div><label>City</label><input value={siteForm.city} onChange={e=>setSiteForm({...siteForm,city:e.target.value})}/></div>
            <div><label>Country</label><input value={siteForm.country} onChange={e=>setSiteForm({...siteForm,country:e.target.value})}/></div>
          </div>
          <div><label>Contact email</label><input type="email" value={siteForm.contactEmail} onChange={e=>setSiteForm({...siteForm,contactEmail:e.target.value})}/></div>
          <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
            <div><label>Status</label><select value={siteForm.status} onChange={e=>setSiteForm({...siteForm,status:e.target.value})}>{['PENDING','ACTIVE','CLOSED'].map(s=><option key={s}>{s}</option>)}</select></div>
            <div><label>Organization</label><select value={siteForm.organization.id} onChange={e=>setSiteForm({...siteForm,organization:{id:e.target.value}})}><option value="">Select</option>{orgs.map((o:any)=><option key={o.id} value={o.id}>{o.name}</option>)}</select></div>
          </div>
          <button className="btn btn-primary" type="submit">Create site</button>
        </form>
      </div>
    </div>
    <div className="grid-2">
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Investigators</div>
        <table style={{width:'100%',borderCollapse:'collapse',fontSize:14}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}><th style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>Name</th><th style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>Role</th><th style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>Site</th></tr></thead>
          <tbody>{invs.map((i:any)=>(<tr key={i.id}><td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}><div style={{fontWeight:600}}>{i.fullName}</div><div style={{fontSize:12,color:'#9bb5bf'}}>{i.email}</div></td><td style={{padding:'10px 8px'}}>{i.role}</td><td style={{padding:'10px 8px'}}>{i.site?.name || '-'}</td></tr>))}
          {invs.length===0 && <tr><td colSpan={3} className="muted" style={{padding:12}}>No investigators.</td></tr>}</tbody>
        </table>
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Add Investigator</div>
        <form onSubmit={createInv} style={{display:'grid',gap:10}}>
          <div><label>Full name</label><input value={invForm.fullName} onChange={e=>setInvForm({...invForm,fullName:e.target.value})} required/></div>
          <div><label>Email</label><input type="email" value={invForm.email} onChange={e=>setInvForm({...invForm,email:e.target.value})} required/></div>
          <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
            <div><label>Specialty</label><input value={invForm.specialty} onChange={e=>setInvForm({...invForm,specialty:e.target.value})}/></div>
            <div><label>Role</label><input value={invForm.role} onChange={e=>setInvForm({...invForm,role:e.target.value})}/></div>
          </div>
          <div><label>Site</label><select value={invForm.site.id} onChange={e=>setInvForm({...invForm,site:{id:e.target.value}})}><option value="">Select site</option>{sites.map((s:any)=><option key={s.id} value={s.id}>{s.name}</option>)}</select></div>
          <button className="btn btn-primary" type="submit">Add investigator</button>
        </form>
      </div>
    </div>
  </div>;
}
