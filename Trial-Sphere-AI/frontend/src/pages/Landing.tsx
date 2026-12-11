import { motion } from 'framer-motion';
import { Link } from 'react-router-dom';
import { Shield, Activity, FlaskConical, Network, ArrowRight, Play, CheckCircle2, Microscope, FileText, Users, BarChart3, Globe2, Lock, Layers } from 'lucide-react';
import { useEffect, useState } from 'react';
import NetworkScene from '../components/NetworkScene';
const heroImg = "https://images.unsplash.com/photo-1532187863486-abf9dbad1b69?auto=format&fit=crop&w=1800&q=80";
const labImg = "https://images.unsplash.com/photo-1579154204601-01588f351e67?auto=format&fit=crop&w=1400&q=80";

export default function Landing(){
  const [scrolled,setScrolled] = useState(false);
  useEffect(()=>{ const onS=()=>setScrolled(window.scrollY>20); window.addEventListener('scroll',onS); return ()=>window.removeEventListener('scroll',onS); },[]);
  return <div className="landing">
    <nav className={`nav ${scrolled?'scrolled':''}`}>
      <div className="container nav-inner">
        <Link to="/" className="brand"><div className="brand-mark"><FlaskConical size={20}/></div>TrialSphere <span style={{color:'#7ae7d9'}}>AI</span></Link>
        <div className="nav-links">
          <a href="#platform">Platform</a><a href="#workflow">Workflow</a><a href="#intelligence">Intelligence</a><a href="#security">Security</a>
        </div>
        <div className="nav-actions">
          <Link to="/login" className="btn btn-ghost btn-sm">Sign in</Link>
          <Link to="/register" className="btn btn-primary btn-sm">Request access <ArrowRight size={16}/></Link>
        </div>
      </div>
    </nav>

    <section className="hero">
      <div className="hero-bg"><img src={heroImg} alt="Clinical research command center visualization" /><div className="hero-overlay"/><div className="hero-grid"/></div>
      <div className="container hero-content">
        <motion.div initial={{opacity:0,y:24}} animate={{opacity:1,y:0}} transition={{duration:0.8}}>
          <div className="section-kicker">Clinical Research Operations Platform</div>
          <h1>Orchestrate every trial with <span className="accent">clarity and control.</span></h1>
          <p className="hero-lead">TrialSphere AI unifies study operations, site coordination, participant workflows, safety reporting, and operational intelligence in one secure command center. Built for research teams who need precision, not guesswork.</p>
          <div className="hero-actions">
            <Link to="/register" className="btn btn-primary">Launch workspace <ArrowRight size={18}/></Link>
            <a href="#platform" className="btn btn-ghost"><Play size={16}/> Explore the platform</a>
          </div>
          <div className="hero-trust">
            <span><CheckCircle2 size={16} color="#7ae7d9"/> Role-based access control</span>
            <span><CheckCircle2 size={16} color="#7ae7d9"/> End-to-end audit trails</span>
            <span><CheckCircle2 size={16} color="#7ae7d9"/> De-identified participant records</span>
          </div>
        </motion.div>
        <motion.div className="card hero-panel" initial={{opacity:0,y:30}} animate={{opacity:1,y:0}} transition={{duration:0.9, delay:0.15}}>
          <div className="panel-header">
            <div><div className="panel-title"><span className="live-dot"/>Live Operations Overview</div><div className="panel-sub">Unified view across active studies</div></div>
            <span className="chip teal">Synced</span>
          </div>
          <div style={{height:220, marginBottom:12, borderRadius:14, overflow:'hidden', border:'1px solid rgba(140,210,220,0.12)', background:'radial-gradient(ellipse at 50% 30%, rgba(79,209,197,0.12), rgba(10,25,35,0.1))'}}>
            <NetworkScene />
          </div>
          <div className="metric-row">
            <div className="metric"><div className="metric-label">Active Studies</div><div className="metric-value">12<span>+2</span></div></div>
            <div className="metric"><div className="metric-label">Enrollment Rate</div><div className="metric-value">87%<span>on track</span></div></div>
            <div className="metric"><div className="metric-label">Open Safety Events</div><div className="metric-value">3<span style={{color:'#ffd88a'}}>review</span></div></div>
            <div className="metric"><div className="metric-label">Data Completeness</div><div className="metric-value">96.4%</div></div>
          </div>
          <div className="timeline">
            <div className="timeline-item"><div className="timeline-dot"/><div><div className="timeline-title">TS-ONC-101 reached 50% enrollment milestone</div><div className="timeline-meta">Boston Research Center • 12 min ago</div></div></div>
            <div className="timeline-item"><div className="timeline-dot blue"/><div><div className="timeline-title">Protocol v1.2 approved and distributed to sites</div><div className="timeline-meta">Document control • 48 min ago</div></div></div>
            <div className="timeline-item"><div className="timeline-dot amber"/><div><div className="timeline-title">Visit window deviation flagged for review</div><div className="timeline-meta">Seoul Clinical Institute • 2 hrs ago</div></div></div>
          </div>
        </motion.div>
      </div>
    </section>

    <section className="section" id="platform">
      <div className="container">
        <div className="section-header">
          <div><div className="section-kicker">The Platform</div><h2>Every layer of trial operations, connected.</h2></div>
          <p>From study setup to closeout, TrialSphere gives research teams a single source of truth with real-time visibility and controlled workflows.</p>
        </div>
        <div className="grid-4">
          {[
            {icon:<FlaskConical size={22}/>, title:'Study Management', desc:'Design, track, and govern trial protocols, milestones, and lifecycle status with structured version control.'},
            {icon:<Users size={22}/>, title:'Participant Workflows', desc:'Manage de-identified enrollment, consent, eligibility screening, and visit schedules with full audit history.'},
            {icon:<Shield size={22}/>, title:'Safety & Compliance', desc:'Record adverse events and protocol deviations with review routing, status tracking, and accountability.'},
            {icon:<BarChart3 size={22}/>, title:'Operational Intelligence', desc:'Forecast enrollment, monitor data quality, and surface operational risk with transparent, explainable analytics.'},
          ].map((f,i)=>(<motion.div key={i} className="card feature-card" initial={{opacity:0,y:20}} whileInView={{opacity:1,y:0}} viewport={{once:true}} transition={{delay:i*0.08}}>
            <div className="feature-icon">{f.icon}</div><h3>{f.title}</h3><p>{f.desc}</p>
          </motion.div>))}
        </div>
      </div>
    </section>

    <section className="section" id="workflow" style={{paddingTop:24}}>
      <div className="container">
        <div className="section-header">
          <div><div className="section-kicker">End-to-End Workflow</div><h2>Built around how clinical research actually runs.</h2></div>
        </div>
        <div className="card workflow">
          {[
            {n:'01',t:'Plan & activate',d:'Register studies, define protocols, activate sites, and assign investigators with clear ownership.'},
            {n:'02',t:'Enroll & consent',d:'Screen participants, capture consent records, and manage enrollment with de-identified data handling.'},
            {n:'03',t:'Execute & capture',d:'Schedule visits, record observations, and maintain complete, auditable research documentation.'},
            {n:'04',t:'Monitor & improve',d:'Track safety signals, deviations, milestones, and data quality through real-time operational dashboards.'},
          ].map((s,i)=>(<div className="workflow-step" key={i}><span className="step-num">{s.n}</span><h4>{s.t}</h4><p>{s.d}</p></div>))}
        </div>
      </div>
    </section>

    <section className="section" id="intelligence" style={{paddingTop:24}}>
      <div className="container showcase">
        <div className="showcase-visual">
          <img src={labImg} alt="Research laboratory environment" />
          <div className="showcase-visual-overlay"/>
          <div className="showcase-visual-content">
            <span className="chip teal" style={{marginBottom:14}}>Operational Intelligence</span>
            <h3>Insight you can trust. Decisions you can defend.</h3>
            <p style={{color:'#d2e3e8', maxWidth:520}}>AI-assisted forecasting and data quality checks support operations—never replacing clinical or regulatory judgment.</p>
          </div>
        </div>
        <div className="card showcase-panel">
          <div className="section-kicker">Intelligence layer</div>
          <h2 style={{fontSize:34, lineHeight:1.15, marginBottom:12}}>Signal, not noise.</h2>
          <p>TrialSphere applies transparent, rule-based and statistical methods to operational data so teams can act early with confidence.</p>
          <div className="stat-list">
            {[
              {icon:<Activity size={18}/>, t:'Enrollment forecasting', d:'Project recruitment timelines from real enrollment velocity and site performance.'},
              {icon:<FileText size={18}/>, t:'Document intelligence', d:'Classify study documents and extract metadata to keep research records organized.'},
              {icon:<Microscope size={18}/>, t:'Data quality monitoring', d:'Detect missing values, out-of-range entries, and inconsistencies before they become risks.'},
              {icon:<Network size={18}/>, t:'Milestone risk signals', d:'Surface at-risk milestones and operational bottlenecks across studies and sites.'},
            ].map((s,i)=>(<div className="stat-item" key={i}><div className="stat-icon">{s.icon}</div><div><h4>{s.t}</h4><p>{s.d}</p></div></div>))}
          </div>
        </div>
      </div>
    </section>

    <section className="section" style={{paddingTop:24}}>
      <div className="container">
        <div className="section-header">
          <div><div className="section-kicker">Command Center</div><h2>A workspace designed for focus.</h2></div>
          <p>Real-time operational data, presented with clarity. No clutter, no vanity metrics—just the signals that matter.</p>
        </div>
        <div className="platform-preview">
          <div className="preview-top">
            <div className="window-dots"><span/><span/><span/></div>
            <div className="preview-url">app.trialsphere.ai / command-center</div>
            <span className="chip teal">Live environment</span>
          </div>
          <div className="preview-body">
            <div className="preview-side">
              {['Command Center','Studies','Sites & Investigators','Participants','Visits','Safety & Compliance','Documents','Analytics','Audit Log'].map((item,i)=>(
                <div key={i} className={`preview-side-item ${i===0?'active':''}`}>{i===0?<Activity size={15}/>:<Layers size={15}/>} {item}</div>
              ))}
            </div>
            <div className="preview-main">
              <div className="preview-kpis">
                {[{l:'Active Studies',v:'12',s:'+2 this month'},{l:'Enrolled Participants',v:'284',s:'87% of target'},{l:'Data Completeness',v:'96.4%',s:'+1.2% vs last week'},{l:'Open Safety Events',v:'3',s:'2 under review'}].map((k,i)=>(
                  <div className="preview-kpi" key={i}><div className="preview-kpi-label">{k.l}</div><div className="preview-kpi-value">{k.v}<small>{k.s}</small></div></div>
                ))}
              </div>
              <div className="preview-charts">
                <div className="preview-chart">
                  <div className="preview-chart-title">Enrollment progress by study</div>
                  <div className="bar-chart">
                    {[{l:'ONC-101',a:62,b:80},{l:'CARD-204',a:48,b:70},{l:'NEU-118',a:35,b:60},{l:'IMM-092',a:78,b:90},{l:'MET-055',a:22,b:50}].map((b,i)=>(
                      <div className="bar-group" key={i}>
                        <div className="bar-pair">
                          <div className="bar teal" style={{height:`${b.a}%`}}/>
                          <div className="bar blue" style={{height:`${b.b}%`, opacity:0.45}}/>
                        </div>
                        <span className="bar-label">{b.l}</span>
                      </div>
                    ))}
                  </div>
                </div>
                <div className="preview-chart">
                  <div className="preview-chart-title">Study status distribution</div>
                  <div className="donut-wrap">
                    <div className="donut"/>
                    <div className="legend">
                      {[{c:'#5fd4c8',l:'Recruiting'},{c:'#6aa9ff',l:'Active'},{c:'#f2c46d',l:'Planned'},{c:'#ff9b9b',l:'On hold'}].map((x,i)=>(
                        <div className="legend-item" key={i}><span className="legend-dot" style={{background:x.c}}/>{x.l}</div>
                      ))}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section className="section" id="security" style={{paddingTop:24}}>
      <div className="container">
        <div className="section-header">
          <div><div className="section-kicker">Security & Governance</div><h2>Built for trust, accountability, and control.</h2></div>
          <p>Clinical research operations demand rigorous access control and traceability. TrialSphere is designed with those foundations from day one.</p>
        </div>
        <div className="grid-3">
          {[
            {icon:<Lock size={22}/>, title:'Role-based access', desc:'Granular permissions for admins, study managers, investigators, coordinators, monitors, and data managers.'},
            {icon:<Globe2 size={22}/>, title:'Audit-ready traceability', desc:'Every critical action is logged with actor, timestamp, and entity context for operational accountability.'},
            {icon:<Shield size={22}/>, title:'Privacy by design', desc:'De-identified participant records, secure authentication, and documented data-handling practices.'},
          ].map((f,i)=>(<div className="card feature-card" key={i}><div className="feature-icon">{f.icon}</div><h3>{f.title}</h3><p>{f.desc}</p></div>))}
        </div>
        <p style={{marginTop:24, fontSize:13, color:'#8faab3', maxWidth:920}}>TrialSphere AI supports research operations and does not provide clinical diagnosis, treatment recommendations, or regulatory determinations. Organizations remain responsible for applicable regulatory and ethics obligations.</p>
      </div>
    </section>

    <section className="section" style={{paddingTop:10, paddingBottom:72}}>
      <div className="container">
        <div className="cta-band">
          <div>
            <div className="section-kicker">Ready to begin</div>
            <h2>Bring order to complex clinical operations.</h2>
            <p>Set up your workspace, connect your team, and manage trials with the visibility and control modern research demands.</p>
          </div>
          <div style={{display:'flex', gap:12, flexWrap:'wrap'}}>
            <Link to="/register" className="btn btn-primary">Create workspace <ArrowRight size={18}/></Link>
            <Link to="/login" className="btn btn-ghost">Sign in</Link>
          </div>
        </div>
      </div>
    </section>

    <footer className="footer">
      <div className="container">
        <div className="footer-grid">
          <div>
            <div className="brand" style={{marginBottom:14}}><div className="brand-mark"><FlaskConical size={20}/></div>TrialSphere <span style={{color:'#7ae7d9'}}>AI</span></div>
            <p style={{fontSize:14, maxWidth:320}}>Clinical research operations and trial intelligence platform for modern research organizations.</p>
          </div>
          <div><h4>Platform</h4><a href="#platform">Capabilities</a><a href="#workflow">Workflow</a><a href="#intelligence">Intelligence</a><a href="#security">Security</a></div>
          <div><h4>Workspace</h4><Link to="/login">Sign in</Link><Link to="/register">Create account</Link><Link to="/app">Command center</Link></div>
          <div><h4>Governance</h4><span style={{display:'block',fontSize:14,color:'#aecaD2',marginBottom:10}}>De-identified demo data</span><span style={{display:'block',fontSize:14,color:'#aecaD2',marginBottom:10}}>Role-based access</span><span style={{display:'block',fontSize:14,color:'#aecaD2'}}>Audit logging</span></div>
        </div>
        <div className="footer-bottom">
          <span>© 2026 TrialSphere AI. Research operations support platform.</span>
          <span>Not a substitute for clinical, ethical, or regulatory authority.</span>
        </div>
      </div>
    </footer>
  </div>;
}
