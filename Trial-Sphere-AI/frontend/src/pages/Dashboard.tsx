
import { useEffect, useState } from 'react';
import api, { getError } from '../api/client';
import StatCard from '../components/StatCard';
import { FlaskConical, Users, Building2, AlertTriangle, CalendarCheck, Activity } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid, PieChart, Pie, Cell } from 'recharts';

export default function Dashboard(){
  const [data,setData]=useState<any>(null); const [err,setErr]=useState(''); const [loading,setLoading]=useState(true);
  const load=async()=>{ try{ setLoading(true); const r=await api.get('/dashboard/summary'); setData(r.data); } catch(e){ setErr(getError(e)); } finally{ setLoading(false);} };
  useEffect(()=>{ load(); },[]);
  if(loading) return <div className="muted">Loading command center...</div>;
  if(err) return <div className="card" style={{padding:20,color:'#ffb3b3'}}>{err} <button className="btn btn-ghost btn-sm" onClick={load} style={{marginLeft:10}}>Retry</button></div>;
  const enroll = (data.enrollmentByStudy||[]).map((x:any)=>({name:x.studyCode, enrolled:x.enrolled, target:x.target}));
  const statusData = Object.entries(data.statusBreakdown||{}).map(([name,value])=>({name, value}));
  const colors:any = {RECRUITING:'#5fd4c8',ACTIVE:'#6aa9ff',PLANNED:'#f2c46d',COMPLETED:'#7ddba0',ON_HOLD:'#ff9b9b',UNKNOWN:'#9bb5bf'};
  return <div>
    <div style={{display:'flex',justifyContent:'space-between',alignItems:'flex-end',gap:16,marginBottom:22,flexWrap:'wrap'}}>
      <div><div className="section-kicker">Operations overview</div><h2 style={{fontSize:30}}>Command Center</h2><p className="muted" style={{marginTop:6}}>Real-time operational snapshot across active clinical research programs.</p></div>
      <button className="btn btn-ghost btn-sm" onClick={load}>Refresh</button>
    </div>
    <div className="grid-4" style={{marginBottom:20}}>
      <StatCard label="Active / Recruiting" value={data.activeStudies} sub={`${data.recruitingStudies} actively recruiting`} icon={FlaskConical} tone="teal" />
      <StatCard label="Enrolled Participants" value={data.enrolledParticipants} sub={`${data.totalParticipants} total registered`} icon={Users} tone="blue" />
      <StatCard label="Research Sites" value={data.totalSites} sub="Across registered organizations" icon={Building2} tone="teal" />
      <StatCard label="Open Safety Events" value={data.openAdverseEvents} sub={`${data.openDeviations} open deviations`} icon={AlertTriangle} tone={data.openAdverseEvents>0?'amber':'teal'} />
    </div>
    <div className="grid-4" style={{marginBottom:20}}>
      <StatCard label="Total Studies" value={data.totalStudies} sub="In portfolio" icon={Activity} tone="blue" />
      <StatCard label="Upcoming Visits" value={data.upcomingVisits} sub="Scheduled visits" icon={CalendarCheck} tone="teal" />
      <StatCard label="Milestones Needing Attention" value={data.milestonesAttention} sub="In progress / at risk" icon={Activity} tone="amber" />
      <StatCard label="Open Deviations" value={data.openDeviations} sub="Protocol deviations" icon={AlertTriangle} tone={data.openDeviations>0?'rose':'teal'} />
    </div>

    <div style={{display:'grid',gridTemplateColumns:'1.5fr 1fr',gap:20, marginBottom:20}}>
      <div className="card" style={{padding:22}}>
        <div style={{display:'flex',justifyContent:'space-between',marginBottom:14}}><div><div style={{fontWeight:600}}>Enrollment by Study</div><div className="muted" style={{fontSize:12,marginTop:4}}>Enrolled vs target (live from database)</div></div></div>
        <div style={{height:300}}>
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={enroll} margin={{top:10,right:10,left:-10,bottom:0}}>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(140,200,210,0.08)" vertical={false} />
              <XAxis dataKey="name" tick={{fill:'#9bb5bf',fontSize:12}} axisLine={false} tickLine={false} />
              <YAxis tick={{fill:'#9bb5bf',fontSize:12}} axisLine={false} tickLine={false} />
              <Tooltip contentStyle={{background:'#102a35',border:'1px solid rgba(140,200,210,0.2)',borderRadius:10,color:'#eef7f8'}} />
              <Bar dataKey="enrolled" fill="#5fd4c8" radius={[6,6,0,0]} name="Enrolled" />
              <Bar dataKey="target" fill="#6aa9ff" radius={[6,6,0,0]} name="Target" opacity={0.45} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
      <div className="card" style={{padding:22}}>
        <div style={{fontWeight:600,marginBottom:4}}>Study Status Distribution</div>
        <div className="muted" style={{fontSize:12,marginBottom:10}}>Portfolio composition</div>
        <div style={{height:260,display:'flex',alignItems:'center'}}>
          <ResponsiveContainer width="100%" height="100%">
            <PieChart>
              <Pie data={statusData} dataKey="value" nameKey="name" innerRadius={65} outerRadius={95} paddingAngle={3}>
                {statusData.map((e:any,i:number)=><Cell key={i} fill={colors[e.name]||'#9bb5bf'} />)}
              </Pie>
              <Tooltip contentStyle={{background:'#102a35',border:'1px solid rgba(140,200,210,0.2)',borderRadius:10,color:'#eef7f8'}} />
            </PieChart>
          </ResponsiveContainer>
        </div>
        <div style={{display:'flex',flexWrap:'wrap',gap:10}}>
          {statusData.map((s:any)=>(<span key={s.name} style={{display:'flex',alignItems:'center',gap:8,fontSize:12,color:'#c5d8dd'}}><span style={{width:10,height:10,borderRadius:3,background:colors[s.name]||'#9bb5bf'}}/>{s.name} ({s.value})</span>))}
        </div>
      </div>
    </div>

    <div className="card" style={{padding:22}}>
      <div style={{fontWeight:600,marginBottom:12}}>Study Enrollment Detail</div>
      <div style={{overflowX:'auto'}}>
        <table style={{width:'100%',borderCollapse:'collapse',fontSize:14}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Study','Status','Target','Enrolled','Progress'].map(h=><th key={h} style={{padding:'10px 8px',borderBottom:'1px solid var(--line)',fontWeight:500}}>{h}</th>)}</tr></thead>
          <tbody>
            {(data.enrollmentByStudy||[]).map((s:any)=>{ const pct = s.target? Math.min(100, Math.round((s.enrolled/s.target)*100)):0; return <tr key={s.studyCode}>
              <td style={{padding:'12px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}><div style={{fontWeight:600,color:'#eef7f8'}}>{s.studyCode}</div><div style={{fontSize:12,color:'#9bb5bf'}}>{s.title}</div></td>
              <td style={{padding:'12px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}><span className={`chip ${s.status==='RECRUITING'?'teal':s.status==='ACTIVE'?'blue':s.status==='PLANNED'?'amber':''}`}>{s.status}</span></td>
              <td style={{padding:'12px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}>{s.target}</td>
              <td style={{padding:'12px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)'}}>{s.enrolled}</td>
              <td style={{padding:'12px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)',minWidth:160}}>
                <div style={{display:'flex',alignItems:'center',gap:10}}><div style={{flex:1,height:7,background:'rgba(255,255,255,0.08)',borderRadius:99}}><div style={{width:`${pct}%`,height:'100%',background:'linear-gradient(90deg,#4fd1c5,#6aa9ff)',borderRadius:99}}/></div><span style={{fontSize:12,color:'#9bb5bf',minWidth:34}}>{pct}%</span></div>
              </td>
            </tr>; })}
            {(!data.enrollmentByStudy||data.enrollmentByStudy.length===0) && <tr><td colSpan={5} style={{padding:20,color:'#9bb5bf'}}>No studies yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  </div>;
}
