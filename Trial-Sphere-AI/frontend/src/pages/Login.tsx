
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { FlaskConical } from 'lucide-react';

export default function Login(){
  const {login} = useAuth(); const nav = useNavigate();
  const [email,setEmail]=useState('admin@trialsphere.ai'); const [password,setPassword]=useState('Admin@123');
  const [err,setErr]=useState(''); const [busy,setBusy]=useState(false);
  const submit=async(e:any)=>{ e.preventDefault(); setErr(''); setBusy(true); try{ await login(email,password); nav('/app'); } catch(ex:any){ setErr(ex?.response?.data?.message||'Login failed'); } finally{setBusy(false);} };
  return <div style={{minHeight:'100vh',display:'grid',gridTemplateColumns:'1.1fr 1fr'}}>
    <div style={{padding:'48px',display:'flex',flexDirection:'column',justifyContent:'space-between',background:'linear-gradient(160deg,#0f2c39,#091a22)',borderRight:'1px solid rgba(140,200,210,0.12)'}}>
      <Link to="/" className="brand"><div className="brand-mark"><FlaskConical size={20}/></div>TrialSphere <span style={{color:'#7ae7d9'}}>AI</span></Link>
      <div style={{maxWidth:520}}>
        <div className="section-kicker">Secure Workspace</div>
        <h1 style={{fontSize:48,lineHeight:1.05,marginBottom:18}}>Research operations, under control.</h1>
        <p style={{fontSize:17,color:'#bfd5db'}}>Sign in to manage studies, participants, visits, safety workflows, and operational intelligence from a single command center.</p>
      </div>
      <p className="muted" style={{fontSize:13}}>For authorized research operations personnel. All activity is logged.</p>
    </div>
    <div style={{padding:'48px',display:'flex',alignItems:'center',justifyContent:'center'}}>
      <form onSubmit={submit} className="card" style={{width:'min(460px,100%)',padding:36}}>
        <h2 style={{fontSize:28,marginBottom:8}}>Sign in</h2>
        <p className="muted" style={{marginBottom:24}}>Use your TrialSphere workspace credentials.</p>
        {err && <div style={{background:'rgba(255,138,138,0.1)',border:'1px solid rgba(255,138,138,0.25)',color:'#ffb3b3',padding:'12px 14px',borderRadius:10,marginBottom:16,fontSize:14}}>{err}</div>}
        <div style={{marginBottom:16}}><label>Email</label><input type="email" value={email} onChange={e=>setEmail(e.target.value)} required /></div>
        <div style={{marginBottom:20}}><label>Password</label><input type="password" value={password} onChange={e=>setPassword(e.target.value)} required /></div>
        <button className="btn btn-primary" style={{width:'100%',justifyContent:'center'}} disabled={busy}>{busy?'Signing in...':'Sign in'}</button>
        <div style={{marginTop:16,padding:'12px 14px',background:'rgba(255,255,255,0.03)',border:'1px solid var(--line)',borderRadius:10,fontSize:12,color:'#9bb5bf'}}>
          Demo: <span style={{color:'#d7eaee'}}>admin@trialsphere.ai / Admin@123</span> or <span style={{color:'#d7eaee'}}>manager@trialsphere.ai / Manager@123</span>
        </div>
        <p style={{marginTop:18,fontSize:14,color:'#9bb5bf'}}>No account? <Link to="/register" style={{color:'#7ae7d9'}}>Create one</Link></p>
      </form>
    </div>
  </div>;
}
