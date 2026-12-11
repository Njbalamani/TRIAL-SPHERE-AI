
import { useEffect, useState } from 'react';
import api, { getError } from '../api/client';

export default function Documents(){
  const [docs,setDocs]=useState<any[]>([]); const [studies,setStudies]=useState<any[]>([]);
  const [form,setForm]=useState({name:'',category:'PROTOCOL',version:'1.0',notes:'',studyId:''});
  const [file,setFile]=useState<File|null>(null);
  const [err,setErr]=useState(''); const [msg,setMsg]=useState('');
  const load=async()=>{ try{ const [d,s]=await Promise.all([api.get('/documents'),api.get('/studies')]); setDocs(d.data); setStudies(s.data);}catch(e){setErr(getError(e));}};
  useEffect(()=>{load();},[]);
  const upload=async(e:any)=>{ e.preventDefault(); if(!file) {setErr('Select a file'); return;} setErr(''); setMsg('');
    try{
      const fd = new FormData();
      fd.append('file', file);
      fd.append('name', form.name || file.name);
      fd.append('category', form.category);
      fd.append('version', form.version);
      fd.append('notes', form.notes);
      if(form.studyId) fd.append('studyId', form.studyId);
      await api.post('/documents', fd, {headers:{'Content-Type':'multipart/form-data'}});
      setMsg('Document uploaded.'); setFile(null); setForm({name:'',category:'PROTOCOL',version:'1.0',notes:'',studyId:''}); load();
    }catch(e){setErr(getError(e));}
  };
  const download=async(doc:any)=>{ try{ const r=await api.get(`/documents/${doc.id}/download`,{responseType:'blob'}); const url=window.URL.createObjectURL(new Blob([r.data])); const a=document.createElement('a'); a.href=url; a.download=doc.name||'document'; a.click(); window.URL.revokeObjectURL(url);}catch(e){setErr(getError(e));}};
  return <div>
    <div style={{marginBottom:20}}><div className="section-kicker">Document Control</div><h2 style={{fontSize:30}}>Study Documents</h2><p className="muted">Manage protocol and operational documents with metadata and controlled access.</p></div>
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}
    {msg && <div className="card" style={{padding:12,marginBottom:12,color:'#8af0e6'}}>{msg}</div>}
    <div style={{display:'grid',gridTemplateColumns:'1.5fr 1fr',gap:20}}>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Document Library</div>
        <table style={{width:'100%',borderCollapse:'collapse',fontSize:14}}>
          <thead><tr style={{color:'#9bb5bf',textAlign:'left'}}>{['Name','Category','Study','Version','Uploaded',''].map(h=><th key={h} style={{padding:'8px',borderBottom:'1px solid var(--line)'}}>{h}</th>)}</tr></thead>
          <tbody>{docs.map((d:any)=>(<tr key={d.id}>
            <td style={{padding:'10px 8px',borderBottom:'1px solid rgba(140,200,210,0.06)',fontWeight:600}}>{d.name}</td>
            <td style={{padding:'10px 8px'}}><span className="chip blue">{d.category}</span></td>
            <td style={{padding:'10px 8px'}}>{d.study?.code||'-'}</td>
            <td style={{padding:'10px 8px'}}>{d.version||'-'}</td>
            <td style={{padding:'10px 8px',fontSize:12,color:'#9bb5bf'}}>{d.uploadedAt? new Date(d.uploadedAt).toLocaleString(): '-'}</td>
            <td style={{padding:'10px 8px'}}><button className="btn btn-ghost btn-sm" onClick={()=>download(d)}>Download</button></td>
          </tr>))}{docs.length===0 && <tr><td colSpan={6} className="muted" style={{padding:12}}>No documents uploaded.</td></tr>}</tbody>
        </table>
      </div>
      <div className="card" style={{padding:20}}>
        <div style={{fontWeight:600,marginBottom:12}}>Upload Document</div>
        <form onSubmit={upload} style={{display:'grid',gap:10}}>
          <div><label>Study (optional)</label><select value={form.studyId} onChange={e=>setForm({...form,studyId:e.target.value})}><option value="">General / Unassigned</option>{studies.map((s:any)=><option key={s.id} value={s.id}>{s.code}</option>)}</select></div>
          <div><label>Display name</label><input value={form.name} onChange={e=>setForm({...form,name:e.target.value})} placeholder="Document name"/></div>
          <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:10}}>
            <div><label>Category</label><select value={form.category} onChange={e=>setForm({...form,category:e.target.value})}>{['PROTOCOL','CONSENT','REPORT','SAFETY','OTHER'].map(c=><option key={c}>{c}</option>)}</select></div>
            <div><label>Version</label><input value={form.version} onChange={e=>setForm({...form,version:e.target.value})}/></div>
          </div>
          <div><label>Notes</label><textarea rows={2} value={form.notes} onChange={e=>setForm({...form,notes:e.target.value})}/></div>
          <div><label>File</label><input type="file" onChange={e=>setFile(e.target.files?.[0]||null)} style={{padding:10}}/></div>
          <button className="btn btn-primary" type="submit">Upload document</button>
        </form>
      </div>
    </div>
  </div>;
}
