
import { useEffect, useState } from 'react';
import api, { getError } from '../api/client';

export default function AuditPage(){
  const [items,setItems]=useState<any[]>([]); const [err,setErr]=useState('');
  const load=async()=>{ try{ const r=await api.get('/audit'); setItems(r.data);}catch(e){setErr(getError(e));}};
  useEffect(()=>{load();},[]);
  return <div>
    <div style={{marginBottom:20}}><div className="section-kicker">Governance</div><h2 style={{fontSize:30}}>Audit Log</h2><p className="muted">Traceable record of key actions across the workspace.</p></div>
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}
    <div className="card" style={{padding:20}}>
      <div style={{overflowX:'auto'}}>
        <table style={{width:'100%',borderCollapse:'collapse',fontSize:13}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Time','Actor','Action','Entity','ID','Details'].map(h=><th key={h} style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>{h}</th>)}</tr></thead>
          <tbody>{items.map((a:any)=>(<tr key={a.id}>
            <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)',whiteSpace:'nowrap'}}>{a.timestamp? new Date(a.timestamp).toLocaleString():''}</td>
            <td style={{padding:'10px 8px'}}>{a.actorEmail}</td>
            <td style={{padding:'10px 8px'}}><span className="chip blue">{a.action}</span></td>
            <td style={{padding:'10px 8px'}}>{a.entityType}</td>
            <td style={{padding:'10px 8px'}}>{a.entityId}</td>
            <td style={{padding:'10px 8px',color:'#b9ced4'}}>{a.details}</td>
          </tr>))}{items.length===0 && <tr><td colSpan={6} className="muted" style={{padding:12}}>No audit events.</td></tr>}</tbody>
        </table>
      </div>
    </div>
  </div>;
}
