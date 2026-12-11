
import { useEffect, useState } from 'react';
import api, { getError } from '../api/client';
import { BrainCircuit, Activity, FileSearch } from 'lucide-react';

export default function Analytics(){
  const [forecast,setForecast]=useState<any>(null); const [dq,setDq]=useState<any>(null); const [docClass,setDocClass]=useState<any>(null);
  const [err,setErr]=useState(''); const [loading,setLoading]=useState(false);
  const [docName,setDocName]=useState('Protocol Amendment v2.0'); const [docContent,setDocContent]=useState('This protocol amendment updates visit windows and consent procedures for the study.');
  const run=async()=>{ setLoading(true); setErr(''); try{ const [f,d]=await Promise.all([api.post('/ai/forecast'), api.post('/ai/data-quality')]); setForecast(f.data); setDq(d.data);}catch(e){setErr(getError(e));}finally{setLoading(false);} };
  useEffect(()=>{run();},[]);
  const classify=async(e:any)=>{ e.preventDefault(); try{ const r=await api.post('/ai/classify-document',{name:docName,content:docContent}); setDocClass(r.data);}catch(e){setErr(getError(e));}};
  return <div>
    <div style={{display:'flex',justifyContent:'space-between',alignItems:'flex-end',gap:16,marginBottom:20,flexWrap:'wrap'}}>
      <div><div className="section-kicker">Intelligence</div><h2 style={{fontSize:30}}>Operational Analytics & AI Insights</h2><p className="muted">Transparent, rule-based operational intelligence for enrollment forecasting and data quality. No clinical predictions.</p></div>
      <button className="btn btn-ghost btn-sm" onClick={run} disabled={loading}>{loading?'Running...':'Refresh analysis'}</button>
    </div>
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}

    <div className="grid-3" style={{marginBottom:20}}>
      <div className="card" style={{padding:20}}>
        <div style={{display:'flex',alignItems:'center',gap:10,marginBottom:10}}><div className="feature-icon" style={{margin:0,width:40,height:40}}><BrainCircuit size={18}/></div><div><div style={{fontWeight:600}}>Enrollment Forecast</div><div className="muted" style={{fontSize:12}}>Heuristic forecast from live study data</div></div></div>
        <div style={{fontSize:13,color:'#b7ccd2'}}>Overall risk: <span className={`chip ${forecast?.overallRisk==='AT_RISK'?'rose':forecast?.overallRisk==='WATCH'?'amber':'teal'}`}>{forecast?.overallRisk||'N/A'}</span></div>
        <div className="muted" style={{fontSize:12,marginTop:10}}>{forecast?.note || 'Run analysis to generate forecast.'}</div>
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{display:'flex',alignItems:'center',gap:10,marginBottom:10}}><div className="feature-icon" style={{margin:0,width:40,height:40}}><Activity size={18}/></div><div><div style={{fontWeight:600}}>Data Quality Score</div><div className="muted" style={{fontSize:12}}>Rule-based observation checks</div></div></div>
        <div style={{fontFamily:'Sora,sans-serif',fontSize:34,fontWeight:600,color:'#7ae7d9'}}>{dq?.summary?.qualityScore ?? '-'}<span style={{fontSize:14,color:'#9bb5bf'}}>/100</span></div>
        <div className="muted" style={{fontSize:12,marginTop:6}}>Completeness: {dq?.summary?.completenessPercent ?? '-'}% • Flagged: {dq?.summary?.flaggedRecords ?? '-'}</div>
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{display:'flex',alignItems:'center',gap:10,marginBottom:10}}><div className="feature-icon" style={{margin:0,width:40,height:40}}><FileSearch size={18}/></div><div><div style={{fontWeight:600}}>Document Intelligence</div><div className="muted" style={{fontSize:12}}>Keyword-based classification (demo)</div></div></div>
        <div className="muted" style={{fontSize:13}}>Classify operational documents into protocol, consent, safety, and more.</div>
      </div>
    </div>

    <div className="grid-2" style={{marginBottom:20}}>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Study Enrollment Forecast</div>
        <div style={{overflowX:'auto'}}>
          <table style={{width:'100%',borderCollapse:'collapse',fontSize:13}}>
            <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Study','Enrolled/Target','Progress','Rate/day','Projected','Risk'].map(h=><th key={h} style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>{h}</th>)}</tr></thead>
            <tbody>{(forecast?.results||[]).map((r:any)=>(<tr key={r.studyId}>
              <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)',fontWeight:600}}>{r.code}</td>
              <td style={{padding:'10px 8px'}}>{r.enrolled} / {r.targetEnrollment}</td>
              <td style={{padding:'10px 8px'}}>{r.progressPercent}%</td>
              <td style={{padding:'10px 8px'}}>{r.enrollmentRatePerDay}</td>
              <td style={{padding:'10px 8px'}}>{r.projectedEnrollmentByEnd}</td>
              <td style={{padding:'10px 8px'}}><span className={`chip ${r.risk==='AT_RISK'?'rose':r.risk==='WATCH'?'amber':'teal'}`}>{r.risk}</span></td>
            </tr>))}{(!forecast?.results||forecast.results.length===0) && <tr><td colSpan={6} className="muted" style={{padding:12}}>No forecast data.</td></tr>}</tbody>
          </table>
        </div>
        {forecast?.message && <div style={{marginTop:10,color:'#ffcc8a',fontSize:13}}>{forecast.message}</div>}
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Data Quality Findings</div>
        <div style={{display:'grid',gridTemplateColumns:'repeat(3,1fr)',gap:10,marginBottom:14}}>
          {[{l:'Total',v:dq?.summary?.totalObservations},{l:'Missing',v:dq?.summary?.missingValues},{l:'Out of range',v:dq?.summary?.outOfRange}].map((x:any)=>(<div key={x.l} style={{padding:12,background:'rgba(255,255,255,0.03)',border:'1px solid var(--line)',borderRadius:10}}><div style={{fontSize:11,color:'#9bb5bf'}}>{x.l}</div><div style={{fontSize:22,fontFamily:'Sora,sans-serif',marginTop:4}}>{x.v ?? '-'}</div></div>))}
        </div>
        <div style={{maxHeight:220,overflow:'auto'}}>
          {(dq?.issues||[]).slice(0,12).map((iss:any,i:number)=>(<div key={i} style={{padding:'10px 0',borderBottom:'1px solid rgba(140,200,210,0.06)',fontSize:13}}>
            <span className={`chip ${iss.severity==='high'?'rose':iss.severity==='medium'?'amber':'blue'}`}>{iss.type}</span>
            <span style={{marginLeft:8,color:'#cfe0e5'}}>{iss.detail}</span>
          </div>))}
          {(!dq?.issues||dq.issues.length===0) && <div className="muted" style={{fontSize:13}}>No issues detected.</div>}
        </div>
        {dq?.message && <div style={{marginTop:10,color:'#ffcc8a',fontSize:13}}>{dq.message}</div>}
      </div>
    </div>

    <div className="card" style={{padding:20}}>
      <div style={{fontWeight:600,marginBottom:12}}>Document Classifier (Operational Triage)</div>
      <form onSubmit={classify} style={{display:'grid',gridTemplateColumns:'1fr 1fr auto',gap:12,alignItems:'end'}}>
        <div><label>Document name</label><input value={docName} onChange={e=>setDocName(e.target.value)}/></div>
        <div><label>Content excerpt</label><input value={docContent} onChange={e=>setDocContent(e.target.value)}/></div>
        <button className="btn btn-primary" type="submit">Classify</button>
      </form>
      {docClass && <div style={{marginTop:16,display:'flex',gap:16,flexWrap:'wrap',alignItems:'center'}}>
        <span className="chip teal">Category: {docClass.category}</span>
        <span className="chip blue">Confidence: {Math.round((docClass.confidence||0)*100)}%</span>
        <span className="muted" style={{fontSize:13}}>Keywords: {(docClass.keywords||[]).join(', ') || 'none'}</span>
        <span className="muted" style={{fontSize:12}}>{docClass.note}</span>
      </div>}
    </div>
  </div>;
}
