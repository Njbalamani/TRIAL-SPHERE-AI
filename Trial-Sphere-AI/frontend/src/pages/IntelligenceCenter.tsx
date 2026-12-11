import { useEffect, useState } from 'react';
import api from '../api/client';
import StatCard from '../components/StatCard';
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid, PieChart, Pie, Cell, LineChart, Line } from 'recharts';
import { Activity, AlertTriangle, FlaskConical, Globe2, ShieldCheck, TrendingUp } from 'lucide-react';

const C=['#4fd1c5','#5a8ef0','#f0b45a','#ef7b7b','#8b7cf0','#7ae7d9'];
export default function IntelligenceCenter(){
  const [summary,setSummary]=useState<any>({});
  const [studies,setStudies]=useState<any[]>([]);
  const [sites,setSites]=useState<any[]>([]);
  const [risks,setRisks]=useState<any[]>([]);
  const [queries,setQueries]=useState<any[]>([]);
  const [campaigns,setCampaigns]=useState<any[]>([]);
  const [err,setErr]=useState('');
  const load=async()=>{ try{
    const [su,st,si,r,q,c]=await Promise.all([api('/ops/summary'),api('/studies'),api('/sites'),api('/ops/risks'),api('/ops/queries'),api('/ops/campaigns')]);
    
  } catch(e:any){ setErr(e.message); } };
  useEffect(()=>{ load(); },[]);
  const statusData = Object.entries(studies.reduce((a:any,s:any)=>{a[s.status||'UNKNOWN']=(a[s.status||'UNKNOWN']||0)+1; return a;},{})).map(([name,value])=>({name,value}));
  const countryData = Object.entries(sites.reduce((a:any,s:any)=>{const k=s.country||'Unknown'; a[k]=(a[k]||0)+1; return a;},{})).map(([name,value])=>({name,sites:value}));
  const riskData = risks.slice(0,8).map((r:any)=>({name:(r.riskType||'Risk').slice(0,18), score:r.riskScore||0, impact:r.impact||0, probability:r.probability||0}));
  const recruitment = campaigns.map((c:any)=>({name:(c.name||'Campaign').slice(0,16), target:c.targetEnrollments||0, actual:c.actualEnrollments||0}));
  return <div>
    <div className="page-head"><div><div className="section-kicker">Intelligence Center</div><h1 className="page-title">Clinical Trial Intelligence</h1><p className="page-sub">Real-time operational intelligence across studies, sites, risk, recruitment, and data quality.</p></div><button className="btn btn-ghost" onClick={load}>Refresh</button></div>
    {err && <div className="card" style={{padding:14,color:'#ffb3b3',marginBottom:16}}>{err}</div>}
    <div className="grid-4" style={{marginBottom:20}}>
      <StatCard label="Active Studies" value={summary.studies??'-'} icon={FlaskConical} tone="teal" />
      <StatCard label="Open Risks" value={summary.openRisks??'-'} icon={AlertTriangle} tone="amber" />
      <StatCard label="Open Queries" value={summary.openQueries??'-'} icon={Activity} tone="blue" />
      <StatCard label="Overdue Milestones" value={summary.overdueMilestones??'-'} icon={TrendingUp} tone="rose" />
    </div>
    <div className="grid-2" style={{marginBottom:20}}>
      <div className="card" style={{padding:22}}>
        <h3 style={{marginBottom:14,fontSize:18}}>Study Status Distribution</h3>
        <div style={{height:280}}><ResponsiveContainer width="100%" height="100%"><PieChart><Pie data={statusData} dataKey="value" nameKey="name" innerRadius={65} outerRadius={100} paddingAngle={3} label>{statusData.map((_,i)=><Cell key={i} fill={C[i%C.length]} />)}</Pie><Tooltip /></PieChart></ResponsiveContainer></div>
      </div>
      <div className="card" style={{padding:22}}>
        <h3 style={{marginBottom:14,fontSize:18}}>Research Sites by Country</h3>
        <div style={{height:280}}><ResponsiveContainer width="100%" height="100%"><BarChart data={countryData}><CartesianGrid stroke="rgba(255,255,255,0.06)" vertical={false}/><XAxis dataKey="name" stroke="#89a6af" /><YAxis stroke="#89a6af" allowDecimals={false}/><Tooltip /><Bar dataKey="sites" fill="#5a8ef0" radius={[8,8,0,0]} /></BarChart></ResponsiveContainer></div>
      </div>
    </div>
    <div className="grid-2" style={{marginBottom:20}}>
      <div className="card" style={{padding:22}}>
        <h3 style={{marginBottom:14,fontSize:18}}>Risk Scores (Rule-based)</h3>
        <div style={{height:280}}><ResponsiveContainer width="100%" height="100%"><BarChart data={riskData}><CartesianGrid stroke="rgba(255,255,255,0.06)" vertical={false}/><XAxis dataKey="name" stroke="#89a6af" /><YAxis stroke="#89a6af" /><Tooltip /><Bar dataKey="score" fill="#f0b45a" radius={[8,8,0,0]} /></BarChart></ResponsiveContainer></div>
        <p className="muted" style={{fontSize:12,marginTop:10}}>Risk scores are operational rule-based indicators (probability x impact), not clinical predictions.</p>
      </div>
      <div className="card" style={{padding:22}}>
        <h3 style={{marginBottom:14,fontSize:18}}>Recruitment Campaign Performance</h3>
        <div style={{height:280}}><ResponsiveContainer width="100%" height="100%"><BarChart data={recruitment}><CartesianGrid stroke="rgba(255,255,255,0.06)" vertical={false}/><XAxis dataKey="name" stroke="#89a6af" /><YAxis stroke="#89a6af" /><Tooltip /><Bar dataKey="target" fill="#5a8ef0" radius={[8,8,0,0]} /><Bar dataKey="actual" fill="#4fd1c5" radius={[8,8,0,0]} /></BarChart></ResponsiveContainer></div>
      </div>
    </div>
    <div className="card" style={{padding:22}}>
      <div style={{display:'flex',justifyContent:'space-between',alignItems:'center',marginBottom:14}}>
        <h3 style={{fontSize:18}}>Operational Signals</h3>
        <span className="pill pill-ok"><ShieldCheck size={13} style={{marginRight:6}}/>Live from API</span>
      </div>
      <div className="grid-4">
        <div className="card" style={{padding:16}}><div className="muted">Open safety events</div><div style={{fontSize:28,fontWeight:700,marginTop:6}}>{summary.openSafetyEvents??'-'}</div></div>
        <div className="card" style={{padding:16}}><div className="muted">Open deviations</div><div style={{fontSize:28,fontWeight:700,marginTop:6}}>{summary.openDeviations??'-'}</div></div>
        <div className="card" style={{padding:16}}><div className="muted">Supply alerts</div><div style={{fontSize:28,fontWeight:700,marginTop:6}}>{summary.supplyAlerts??'-'}</div></div>
        <div className="card" style={{padding:16}}><div className="muted">Training expired</div><div style={{fontSize:28,fontWeight:700,marginTop:6}}>{summary.trainingExpired??'-'}</div></div>
      </div>
    </div>
  </div>;
}
