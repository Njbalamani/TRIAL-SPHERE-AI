
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { FlaskConical } from 'lucide-react';

export default function Register(){
  const {register} = useAuth(); const nav = useNavigate();
  const [form,setForm]=useState({fullName:'',email:'',password:'',organizationName:'',role:'COORDINATOR'});
  const [err,setErr]=useState(''); const [busy,setBusy]=useState(false);
  const set=(k:string,v:string)=>setForm({...form,[k]:v});
  const submit=async(e:any)=>{ e.preventDefault(); setErr(''); setBusy(true); try{ await register({...form, roles:[form.role]}); nav('/app'); } catch(ex:any){ setErr(ex?.response?.data?.message||'Registration failed'); } finally{setBusy(false);} };
  return <div style={{minHeight:'100vh',display:'grid',gridTemplateColumns:'1.1fr 1fr'}}>
    <div style={{padding:'48px',display:'flex',flexDirection:'column',justifyContent:'space-between',background:'linear-gradient(160deg,#0f2c39,#091a22)',borderRight:'1px solid rgba(140,200,210,0.12)'}}>
      <Link to="/" className="brand"><div className="brand-mark"><FlaskConical size={20}/></div>TrialSphere <span style={{color:'#7ae7d9'}}>AI</span></Link>
      <div style={{maxWidth:520}}>
        <div className="section-kicker">Create Workspace Access</div>
        <h1 style={{fontSize:46,lineHeight:1.08,marginBottom:18}}>Set up your research command center.</h1>
        <p style={{fontSize:17,color:'#bfd5db'}}>Create an account to coordinate studies, sites, participants, and operational workflows with built-in traceability.</p>
      </div>
      <p className="muted" style={{fontSize:13}}>Use de-identified/synthetic data for demos. All actions are auditable.</p>
    </div>
    <div style={{padding:'48px',display:'flex',alignItems:'center',justifyContent:'center'}}>
      <form onSubmit={submit} className="card" style={{width:'min(500px,100%)',padding:36}}>
        <h2 style={{fontSize:28,marginBottom:8}}>Create account</h2>
        <p className="muted" style={{marginBottom:24}}>Provision your workspace access.</p>
        {err && <div style={{background:'rgba(255,138,138,0.1)',border:'1px solid rgba(255,138,138,0.25)',color:'#ffb3b3',padding:'12px 14px',borderRadius:10,marginBottom:16,fontSize:14}}>{err}</div>}
        <div style={{marginBottom:14}}><label>Full name</label><input value={form.fullName} onChange={e=>set('fullName',e.target.value)} required /></div>
        <div style={{marginBottom:14}}><label>Work email</label><input type="email" value={form.email} onChange={e=>set('email',e.target.value)} required /></div>
        <div style={{marginBottom:14}}><label>Organization</label><input value={form.organizationName} onChange={e=>set('organizationName',e.target.value)} placeholder="Research organization name" /></div>
        <div style={{marginBottom:14}}><label>Role</label>
          <select value={form.role} onChange={e=>set('role',e.target.value)}>
            {['ADMIN','STUDY_MANAGER','INVESTIGATOR','COORDINATOR','MONITOR','DATA_MANAGER'].map(r=><option key={r} value={r}>{r.replace('_',' ')}</option>)}
          </select>
        </div>
        <div style={{marginBottom:20}}><label>Password</label><input type="password" value={form.password} onChange={e=>set('password',e.target.value)} minLength={6} required /></div>
        <button className="btn btn-primary" style={{width:'100%',justifyContent:'center'}} disabled={busy}>{busy?'Creating account...':'Create account'}</button>
        <p style={{marginTop:18,fontSize:14,color:'#9bb5bf'}}>Already have access? <Link to="/login" style={{color:'#7ae7d9'}}>Sign in</Link></p>
      </form>
    </div>
  </div>;
}
