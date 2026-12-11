
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { FlaskConical, LayoutDashboard, BookOpen, Building2, Users, CalendarCheck, ShieldAlert, FileText, BrainCircuit, ScrollText, LogOut, Bell, Search, Radar, Workflow, Boxes } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const nav = [
  {to:'/app', label:'Command Center', icon:LayoutDashboard, end:true},
  {to:'/app/studies', label:'Studies', icon:BookOpen},
  {to:'/app/sites', label:'Sites & Investigators', icon:Building2},
  {to:'/app/participants', label:'Participants', icon:Users},
  {to:'/app/visits', label:'Visits', icon:CalendarCheck},
  {to:'/app/safety', label:'Safety & Compliance', icon:ShieldAlert},
  {to:'/app/documents', label:'Documents', icon:FileText},
  {to:'/app/analytics', label:'AI Analytics', icon:BrainCircuit},
  {to:'/app/intelligence', label:'Intelligence Center', icon:Radar},
  {to:'/app/operations', label:'Operations Hub', icon:Workflow},
  {to:'/app/platform', label:'Platform Modules', icon:Boxes},
  {to:'/app/audit', label:'Audit Log', icon:ScrollText},
];

export default function AppLayout(){
  const {user, logout} = useAuth(); const loc = useLocation();
  const title = nav.find(n=> n.end ? loc.pathname==='/app' : loc.pathname.startsWith(n.to))?.label || 'Workspace';
  return <div style={{display:'grid',gridTemplateColumns:'270px 1fr',minHeight:'100vh'}}>
    <aside style={{background:'rgba(8,22,30,0.85)',borderRight:'1px solid var(--line)',padding:'22px 16px',display:'flex',flexDirection:'column',position:'sticky',top:0,height:'100vh'}}>
      <div className="brand" style={{padding:'8px 10px',marginBottom:28}}><div className="brand-mark"><FlaskConical size={20}/></div>TrialSphere <span style={{color:'#7ae7d9'}}>AI</span></div>
      <div style={{fontSize:11,color:'#7f9aa5',letterSpacing:'0.12em',padding:'0 14px',marginBottom:10,fontWeight:700}}>WORKSPACE</div>
      <nav style={{display:'flex',flexDirection:'column',gap:4,flex:1}}>
        {nav.map(n=>{ const Icon=n.icon; return <NavLink key={n.to} to={n.to} end={n.end} className={({isActive})=>''} style={({isActive})=>({
          display:'flex',alignItems:'center',gap:12,padding:'11px 14px',borderRadius:12,fontSize:14,color:isActive?'#8ff2e8':'#b7ccd2',
          background:isActive?'rgba(79,209,197,0.10)':'transparent', border:'1px solid', borderColor:isActive?'rgba(79,209,197,0.18)':'transparent'
        })}><Icon size={17}/>{n.label}</NavLink>; })}
      </nav>
      <div style={{marginTop:16,padding:'14px',borderTop:'1px solid var(--line)'}}>
        <div style={{fontSize:14,color:'#e8f3f5',fontWeight:600}}>{user?.fullName}</div>
        <div style={{fontSize:12,color:'#8faab3',marginTop:2}}>{user?.roles?.join(', ')}</div>
        <button onClick={logout} style={{marginTop:12,display:'flex',alignItems:'center',gap:8,color:'#aecaD2',fontSize:13,padding:'8px 0'}}><LogOut size={15}/> Sign out</button>
      </div>
    </aside>
    <div style={{minWidth:0}}>
      <header style={{height:72,borderBottom:'1px solid var(--line)',display:'flex',alignItems:'center',justifyContent:'space-between',padding:'0 28px',position:'sticky',top:0,background:'rgba(7,19,26,0.82)',backdropFilter:'blur(12px)',zIndex:20}}>
        <div>
          <div style={{fontSize:12,color:'#7f9aa5',letterSpacing:'0.08em',textTransform:'uppercase',marginBottom:4}}>TrialSphere Operations</div>
          <div style={{fontFamily:'Sora,sans-serif',fontSize:20,fontWeight:600}}>{title}</div>
        </div>
        <div style={{display:'flex',alignItems:'center',gap:16}}>
          <div style={{display:'flex',alignItems:'center',gap:10,background:'rgba(255,255,255,0.03)',border:'1px solid var(--line)',padding:'10px 14px',borderRadius:12,color:'#8faab3',fontSize:13,minWidth:260}}>
            <Search size={15}/> <span>Search workspace...</span>
          </div>
          <div style={{width:40,height:40,borderRadius:12,border:'1px solid var(--line)',display:'flex',alignItems:'center',justifyContent:'center',color:'#aecaD2',background:'rgba(255,255,255,0.03)'}}><Bell size={17}/></div>
          <div style={{width:40,height:40,borderRadius:12,background:'linear-gradient(135deg,#4fd1c5,#5a8ef0)',display:'flex',alignItems:'center',justifyContent:'center',color:'#042229',fontWeight:700,fontSize:14}}>
            {user?.fullName?.split(' ').map(s=>s[0]).slice(0,2).join('')}
          </div>
        </div>
      </header>
      <main style={{padding:28}}>
        <Outlet/>
      </main>
    </div>
  </div>;
}
