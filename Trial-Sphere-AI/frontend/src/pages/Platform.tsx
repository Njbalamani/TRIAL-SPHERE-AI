import { useEffect, useState } from 'react';
import api from '../api/client';

type Tab='edc'|'tmf'|'monitoring'|'contracts'|'questionnaires'|'reconciliation'|'resources';
const tabs:{k:Tab,label:string}[]=[
  {k:'edc',label:'eCRF / EDC'},
  {k:'tmf',label:'eTMF 2.0'},
  {k:'monitoring',label:'Monitoring'},
  {k:'contracts',label:'Contracts'},
  {k:'questionnaires',label:'Patient Outcomes'},
  {k:'reconciliation',label:'Reconciliation'},
  {k:'resources',label:'Resource Planning'},
];

export default function Platform(){
  const [tab,setTab]=useState<Tab>('edc');
  const [msg,setMsg]=useState(''); const [err,setErr]=useState('');
  const [forms,setForms]=useState<any[]>([]); const [fields,setFields]=useState<any[]>([]); const [subs,setSubs]=useState<any[]>([]);
  const [tmf,setTmf]=useState<any[]>([]); const [tmfStats,setTmfStats]=useState<any>({}); const [monitoring,setMonitoring]=useState<any[]>([]); const [contracts,setContracts]=useState<any[]>([]);
  const [qs,setQs]=useState<any[]>([]); const [qrs,setQrs]=useState<any[]>([]); const [recs,setRecs]=useState<any[]>([]); const [resources,setResources]=useState<any[]>([]);
  const [studies,setStudies]=useState<any[]>([]); const [participants,setParticipants]=useState<any[]>([]);
  const [formForm,setFormForm]=useState<any>({name:'New eCRF',versionLabel:'v1',status:'DRAFT',description:''});
  const [fieldForm,setFieldForm]=useState<any>({form:{id:''},label:'New field',fieldKey:'new_field',fieldType:'TEXT',requiredField:false,sortOrder:0,optionsCsv:'',validationRule:''});
  const [subForm,setSubForm]=useState<any>({form:{id:''},study:{id:''},participant:{id:''},status:'DRAFT',dataJson:'{"value":""}'});
  const [tmfForm,setTmfForm]=useState<any>({artifactName:'Protocol signature page',tmfSection:'01-Trial Management',artifactType:'Essential Document',status:'DRAFT',versionLabel:'v1',ownerName:'' ,notes:''});
  const [monForm,setMonForm]=useState<any>({visitType:'REMOTE',status:'PLANNED',monitorName:'',findings:'',followUpActions:''});
  const [conForm,setConForm]=useState<any>({contractType:'Site Agreement',partyName:'',status:'DRAFT',currency:'USD',valueAmount:0,notes:''});
  const [qForm,setQForm]=useState<any>({title:'Participant wellness check-in',status:'ACTIVE',questionsJson:'[{"key":"fatigue","label":"Fatigue level (0-10)","type":"NUMBER","required":true}]'});
  const [qrForm,setQrForm]=useState<any>({questionnaire:{id:''},participant:{id:''},status:'SUBMITTED',answersJson:'{"fatigue":2}'});
  const [recForm,setRecForm]=useState<any>({sourceA:'EDC',sourceB:'Lab export',discrepancy:'Value mismatch',severity:'MEDIUM',status:'OPEN',assignedTo:''});
  const [resForm,setResForm]=useState<any>({resourceName:'Clinical Research Coordinator',role:'Coordinator',status:'PLANNED',allocationPercent:50,notes:''});

  const load=async()=>{
    setErr('');
    try{
      const [f,fd,sb,t,tc,m,c,q,qr,rc,rs,st,pt]=await Promise.all([
        api.get('/platform/edc/forms'), api.get('/platform/edc/fields'), api.get('/platform/edc/submissions'),
        api.get('/platform/tmf'), api.get('/platform/tmf/completeness'), api.get('/platform/monitoring'), api.get('/platform/contracts'),
        api.get('/platform/questionnaires'), api.get('/platform/questionnaire-responses'), api.get('/platform/reconciliation'), api.get('/platform/resources'),
        api.get('/studies'), api.get('/participants')
      ]);
      setForms(f.data||[]); setFields(fd.data||[]); setSubs(sb.data||[]); setTmf(t.data||[]); setTmfStats(tc.data||{}); setMonitoring(m.data||[]); setContracts(c.data||[]);
      setQs(q.data||[]); setQrs(qr.data||[]); setRecs(rc.data||[]); setResources(rs.data||[]); setStudies(st.data||[]); setParticipants(pt.data||[]);
    }catch(e:any){ setErr(e?.response?.data?.message||e.message); }
  };
  useEffect(()=>{ load(); },[]);
  const post=async(url:string, body:any)=>{ setMsg(''); setErr(''); try{ await api.post(url,body); setMsg('Saved.'); await load(); } catch(e:any){ setErr(e?.response?.data?.message||e.message); } };
  const I=({label,value,onChange,type='text'}:any)=><label style={{display:'flex',flexDirection:'column',gap:6,fontSize:13,color:'#b7ccd2'}}>{label}<input className="input" type={type} value={value??''} onChange={e=>onChange(type==='number'?Number(e.target.value):e.target.value)} /></label>;
  const S=({label,value,onChange,options}:any)=><label style={{display:'flex',flexDirection:'column',gap:6,fontSize:13,color:'#b7ccd2'}}>{label}<select className="input" value={value??''} onChange={e=>onChange(e.target.value)}><option value="">Select</option>{options.map((o:any)=><option key={o.value??o} value={o.value??o}>{o.label??o}</option>)}</select></label>;
  const T=({rows,cols,action}:any)=><div style={{overflowX:'auto'}}><table style={{width:'100%',borderCollapse:'collapse'}}><thead><tr>{cols.map((c:string)=><th key={c} style={{textAlign:'left',padding:'10px 8px',color:'#8faab3',fontSize:12,borderBottom:'1px solid var(--line)'}}>{c}</th>)}{action&&<th></th>}</tr></thead><tbody>{rows.map((r:any,i:number)=><tr key={r.id??i}>{cols.map((c:string)=><td key={c} style={{padding:'10px 8px',borderBottom:'1px solid var(--line)',fontSize:13}}>{typeof r[c]==='object'? (r[c]?.name||r[c]?.title||r[c]?.code||r[c]?.participantCode||r[c]?.id||'-') : String(r[c]??'-')}</td>)}{action&&<td style={{padding:'10px 8px',borderBottom:'1px solid var(--line)'}}>{action(r)}</td>}</tr>)}{!rows.length && <tr><td colSpan={cols.length+(action?1:0)} style={{padding:14}} className="muted">No records yet.</td></tr>}</tbody></table></div>;

  return <div>
    <div className="page-head"><div><div className="section-kicker">Enterprise Platform</div><h1 className="page-title">Clinical Platform Modules</h1><p className="page-sub">Real eCRF/eTMF/monitoring/contracts/PRO/reconciliation/resource workflows connected to APIs and database.</p></div><button className="btn btn-ghost" onClick={load}>Refresh</button></div>
    <div style={{display:'flex',gap:8,flexWrap:'wrap',marginBottom:18}}>{tabs.map(t=><button key={t.k} className={`btn ${tab===t.k?'btn-primary':'btn-ghost'}`} style={{padding:'9px 14px'}} onClick={()=>setTab(t.k)}>{t.label}</button>)}</div>
    {msg && <div className="card" style={{padding:12,marginBottom:12,color:'#8ff2e8'}}>{msg}</div>}
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}

    {tab==='edc' && <div className="grid-2" style={{alignItems:'start'}}>
      <div className="card" style={{padding:20}}>
        <h3 style={{marginBottom:12}}>eCRF Form Builder</h3>
        <div className="grid-2"><I label="Form name" value={formForm.name} onChange={(v:any)=>setFormForm({...formForm,name:v})} /><I label="Version" value={formForm.versionLabel} onChange={(v:any)=>setFormForm({...formForm,versionLabel:v})} /><S label="Study" value={formForm.study?.id||''} onChange={(v:any)=>setFormForm({...formForm,study:v?{id:Number(v)}:null})} options={studies.map((s:any)=>({value:s.id,label:`${s.code} - ${s.title}`}))} /><S label="Status" value={formForm.status} onChange={(v:any)=>setFormForm({...formForm,status:v})} options={['DRAFT','PUBLISHED','RETIRED']} /></div>
        <div style={{marginTop:10}}><I label="Description" value={formForm.description} onChange={(v:any)=>setFormForm({...formForm,description:v})} /></div>
        <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/edc/forms',formForm)}>Save form</button>
        <hr style={{border:'none',borderTop:'1px solid var(--line)',margin:'18px 0'}} />
        <h4 style={{marginBottom:10}}>Add Field</h4>
        <div className="grid-2"><S label="Form" value={fieldForm.form?.id||''} onChange={(v:any)=>setFieldForm({...fieldForm,form:{id:Number(v)}})} options={forms.map((f:any)=>({value:f.id,label:f.name}))} /><I label="Label" value={fieldForm.label} onChange={(v:any)=>setFieldForm({...fieldForm,label:v,fieldKey:v.toLowerCase().replace(/[^a-z0-9]+/g,'_')})} /><I label="Field key" value={fieldForm.fieldKey} onChange={(v:any)=>setFieldForm({...fieldForm,fieldKey:v})} /><S label="Type" value={fieldForm.fieldType} onChange={(v:any)=>setFieldForm({...fieldForm,fieldType:v})} options={['TEXT','NUMBER','DATE','SELECT','BOOLEAN','TEXTAREA']} /><I label="Sort order" type="number" value={fieldForm.sortOrder} onChange={(v:any)=>setFieldForm({...fieldForm,sortOrder:v})} /><I label="Options CSV (for SELECT)" value={fieldForm.optionsCsv} onChange={(v:any)=>setFieldForm({...fieldForm,optionsCsv:v})} /></div>
        <label style={{display:'flex',gap:8,alignItems:'center',marginTop:10,fontSize:13}}><input type="checkbox" checked={!!fieldForm.requiredField} onChange={e=>setFieldForm({...fieldForm,requiredField:e.target.checked})}/> Required field</label>
        <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/edc/fields',fieldForm)}>Add field</button>
      </div>
      <div className="card" style={{padding:20}}>
        <h3 style={{marginBottom:12}}>Forms & Fields</h3>
        <T rows={forms} cols={['id','name','versionLabel','status']} />
        <h4 style={{margin:'16px 0 10px'}}>Fields</h4>
        <T rows={fields} cols={['id','label','fieldKey','fieldType','requiredField','sortOrder']} />
        <hr style={{border:'none',borderTop:'1px solid var(--line)',margin:'18px 0'}} />
        <h4 style={{marginBottom:10}}>Create Submission</h4>
        <div className="grid-2"><S label="Form" value={subForm.form?.id||''} onChange={(v:any)=>setSubForm({...subForm,form:{id:Number(v)}})} options={forms.map((f:any)=>({value:f.id,label:f.name}))} /><S label="Study" value={subForm.study?.id||''} onChange={(v:any)=>setSubForm({...subForm,study:{id:Number(v)}})} options={studies.map((s:any)=>({value:s.id,label:s.code}))} /><S label="Participant" value={subForm.participant?.id||''} onChange={(v:any)=>setSubForm({...subForm,participant:v?{id:Number(v)}:null})} options={participants.map((p:any)=>({value:p.id,label:p.participantCode}))} /><S label="Status" value={subForm.status} onChange={(v:any)=>setSubForm({...subForm,status:v})} options={['DRAFT','SUBMITTED','REVIEWED','LOCKED']} /></div>
        <div style={{marginTop:10}}><I label="Data JSON" value={subForm.dataJson} onChange={(v:any)=>setSubForm({...subForm,dataJson:v})} /></div>
        <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/edc/submissions',subForm)}>Save submission</button>
        <h4 style={{margin:'16px 0 10px'}}>Submissions</h4>
        <T rows={subs} cols={['id','status','submittedBy','updatedAt']} action={(r:any)=> r.status!=='LOCKED' ? <button className="btn btn-ghost" style={{padding:'6px 10px'}} onClick={()=>post(`/platform/edc/submissions/${r.id}/lock`,{})}>Lock</button> : <span className="muted">Locked</span>} />
      </div>
    </div>}

    {tab==='tmf' && <div className="card" style={{padding:20}}>
      <div style={{display:'flex',justifyContent:'space-between',alignItems:'center',marginBottom:12}}><h3>eTMF Artifact</h3><a className="btn btn-ghost" href="/api/reports/tmf.csv" target="_blank" rel="noreferrer">Export CSV</a></div>
      <div className="grid-4" style={{marginBottom:16}}>
        <div className="card" style={{padding:12}}><div className="muted">Completeness</div><div style={{fontSize:24,fontWeight:700}}>{tmfStats.completenessPercent ?? 0}%</div></div>
        <div className="card" style={{padding:12}}><div className="muted">Approved</div><div style={{fontSize:24,fontWeight:700}}>{tmfStats.approved ?? 0}</div></div>
        <div className="card" style={{padding:12}}><div className="muted">Missing</div><div style={{fontSize:24,fontWeight:700}}>{tmfStats.missing ?? 0}</div></div>
        <div className="card" style={{padding:12}}><div className="muted">Expired</div><div style={{fontSize:24,fontWeight:700}}>{tmfStats.expired ?? 0}</div></div>
      </div>
      <div className="grid-4"><I label="Artifact name" value={tmfForm.artifactName} onChange={(v:any)=>setTmfForm({...tmfForm,artifactName:v})} /><I label="Section" value={tmfForm.tmfSection} onChange={(v:any)=>setTmfForm({...tmfForm,tmfSection:v})} /><I label="Type" value={tmfForm.artifactType} onChange={(v:any)=>setTmfForm({...tmfForm,artifactType:v})} /><S label="Status" value={tmfForm.status} onChange={(v:any)=>setTmfForm({...tmfForm,status:v})} options={['MISSING','DRAFT','REVIEW','APPROVED','EXPIRED']} /><I label="Version" value={tmfForm.versionLabel} onChange={(v:any)=>setTmfForm({...tmfForm,versionLabel:v})} /><I label="Owner" value={tmfForm.ownerName} onChange={(v:any)=>setTmfForm({...tmfForm,ownerName:v})} /><S label="Study" value={tmfForm.study?.id||''} onChange={(v:any)=>setTmfForm({...tmfForm,study:v?{id:Number(v)}:null})} options={studies.map((s:any)=>({value:s.id,label:s.code}))} /><I label="Notes" value={tmfForm.notes} onChange={(v:any)=>setTmfForm({...tmfForm,notes:v})} /></div>
      <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/tmf',tmfForm)}>Save artifact</button>
      <div style={{marginTop:18}}><T rows={tmf} cols={['id','artifactName','tmfSection','artifactType','status','versionLabel','ownerName']} /></div>
    </div>}

    {tab==='monitoring' && <div className="card" style={{padding:20}}>
      <h3 style={{marginBottom:12}}>Monitoring Visit</h3>
      <div className="grid-4"><S label="Type" value={monForm.visitType} onChange={(v:any)=>setMonForm({...monForm,visitType:v})} options={['ON_SITE','REMOTE']} /><S label="Status" value={monForm.status} onChange={(v:any)=>setMonForm({...monForm,status:v})} options={['PLANNED','COMPLETED','CANCELLED']} /><I label="Monitor name" value={monForm.monitorName} onChange={(v:any)=>setMonForm({...monForm,monitorName:v})} /><S label="Study" value={monForm.study?.id||''} onChange={(v:any)=>setMonForm({...monForm,study:v?{id:Number(v)}:null})} options={studies.map((s:any)=>({value:s.id,label:s.code}))} /><I label="Findings" value={monForm.findings} onChange={(v:any)=>setMonForm({...monForm,findings:v})} /><I label="Follow-up actions" value={monForm.followUpActions} onChange={(v:any)=>setMonForm({...monForm,followUpActions:v})} /></div>
      <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/monitoring',monForm)}>Save monitoring visit</button>
      <div style={{marginTop:18}}><T rows={monitoring} cols={['id','visitType','status','monitorName','scheduledDate','completedDate']} /></div>
    </div>}

    {tab==='contracts' && <div className="card" style={{padding:20}}>
      <h3 style={{marginBottom:12}}>Contract Record</h3>
      <div className="grid-4"><I label="Contract type" value={conForm.contractType} onChange={(v:any)=>setConForm({...conForm,contractType:v})} /><I label="Party name" value={conForm.partyName} onChange={(v:any)=>setConForm({...conForm,partyName:v})} /><S label="Status" value={conForm.status} onChange={(v:any)=>setConForm({...conForm,status:v})} options={['DRAFT','IN_REVIEW','APPROVED','ACTIVE','EXPIRED']} /><I label="Value" type="number" value={conForm.valueAmount} onChange={(v:any)=>setConForm({...conForm,valueAmount:v})} /><I label="Currency" value={conForm.currency} onChange={(v:any)=>setConForm({...conForm,currency:v})} /><S label="Study" value={conForm.study?.id||''} onChange={(v:any)=>setConForm({...conForm,study:v?{id:Number(v)}:null})} options={studies.map((s:any)=>({value:s.id,label:s.code}))} /><I label="Notes" value={conForm.notes} onChange={(v:any)=>setConForm({...conForm,notes:v})} /></div>
      <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/contracts',conForm)}>Save contract</button>
      <div style={{marginTop:18}}><T rows={contracts} cols={['id','contractType','partyName','status','valueAmount','currency']} /></div>
    </div>}

    {tab==='questionnaires' && <div className="grid-2" style={{alignItems:'start'}}>
      <div className="card" style={{padding:20}}>
        <h3 style={{marginBottom:12}}>Questionnaire Builder</h3>
        <div className="grid-2"><I label="Title" value={qForm.title} onChange={(v:any)=>setQForm({...qForm,title:v})} /><S label="Status" value={qForm.status} onChange={(v:any)=>setQForm({...qForm,status:v})} options={['DRAFT','ACTIVE','CLOSED']} /><S label="Study" value={qForm.study?.id||''} onChange={(v:any)=>setQForm({...qForm,study:v?{id:Number(v)}:null})} options={studies.map((s:any)=>({value:s.id,label:s.code}))} /></div>
        <div style={{marginTop:10}}><I label="Questions JSON" value={qForm.questionsJson} onChange={(v:any)=>setQForm({...qForm,questionsJson:v})} /></div>
        <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/questionnaires',qForm)}>Save questionnaire</button>
        <h4 style={{margin:'18px 0 10px'}}>Questionnaires</h4>
        <T rows={qs} cols={['id','title','status']} />
      </div>
      <div className="card" style={{padding:20}}>
        <h3 style={{marginBottom:12}}>Record Response (Operational capture)</h3>
        <div className="grid-2"><S label="Questionnaire" value={qrForm.questionnaire?.id||''} onChange={(v:any)=>setQrForm({...qrForm,questionnaire:{id:Number(v)}})} options={qs.map((q:any)=>({value:q.id,label:q.title}))} /><S label="Participant" value={qrForm.participant?.id||''} onChange={(v:any)=>setQrForm({...qrForm,participant:v?{id:Number(v)}:null})} options={participants.map((p:any)=>({value:p.id,label:p.participantCode}))} /><S label="Status" value={qrForm.status} onChange={(v:any)=>setQrForm({...qrForm,status:v})} options={['SUBMITTED','REVIEWED']} /></div>
        <div style={{marginTop:10}}><I label="Answers JSON" value={qrForm.answersJson} onChange={(v:any)=>setQrForm({...qrForm,answersJson:v})} /></div>
        <p className="muted" style={{fontSize:12,marginTop:10}}>Operational capture only. No medical conclusions are generated.</p>
        <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/questionnaire-responses',qrForm)}>Save response</button>
        <h4 style={{margin:'18px 0 10px'}}>Responses</h4>
        <T rows={qrs} cols={['id','status','submittedAt']} />
      </div>
    </div>}

    {tab==='reconciliation' && <div className="card" style={{padding:20}}>
      <h3 style={{marginBottom:12}}>Data Reconciliation Case</h3>
      <div className="grid-4"><I label="Source A" value={recForm.sourceA} onChange={(v:any)=>setRecForm({...recForm,sourceA:v})} /><I label="Source B" value={recForm.sourceB} onChange={(v:any)=>setRecForm({...recForm,sourceB:v})} /><I label="Discrepancy" value={recForm.discrepancy} onChange={(v:any)=>setRecForm({...recForm,discrepancy:v})} /><S label="Severity" value={recForm.severity} onChange={(v:any)=>setRecForm({...recForm,severity:v})} options={['LOW','MEDIUM','HIGH','CRITICAL']} /><S label="Status" value={recForm.status} onChange={(v:any)=>setRecForm({...recForm,status:v})} options={['OPEN','IN_REVIEW','RESOLVED']} /><I label="Assigned to" value={recForm.assignedTo} onChange={(v:any)=>setRecForm({...recForm,assignedTo:v})} /><S label="Study" value={recForm.study?.id||''} onChange={(v:any)=>setRecForm({...recForm,study:v?{id:Number(v)}:null})} options={studies.map((s:any)=>({value:s.id,label:s.code}))} /></div>
      <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/reconciliation',recForm)}>Save case</button>
      <div style={{marginTop:18}}><T rows={recs} cols={['id','sourceA','sourceB','discrepancy','severity','status','assignedTo']} /></div>
    </div>}

    {tab==='resources' && <div className="card" style={{padding:20}}>
      <h3 style={{marginBottom:12}}>Resource Allocation</h3>
      <div className="grid-4"><I label="Resource name" value={resForm.resourceName} onChange={(v:any)=>setResForm({...resForm,resourceName:v})} /><I label="Role" value={resForm.role} onChange={(v:any)=>setResForm({...resForm,role:v})} /><S label="Status" value={resForm.status} onChange={(v:any)=>setResForm({...resForm,status:v})} options={['PLANNED','ACTIVE','COMPLETED']} /><I label="Allocation %" type="number" value={resForm.allocationPercent} onChange={(v:any)=>setResForm({...resForm,allocationPercent:v})} /><S label="Study" value={resForm.study?.id||''} onChange={(v:any)=>setResForm({...resForm,study:v?{id:Number(v)}:null})} options={studies.map((s:any)=>({value:s.id,label:s.code}))} /><I label="Notes" value={resForm.notes} onChange={(v:any)=>setResForm({...resForm,notes:v})} /></div>
      <button className="btn btn-primary" style={{marginTop:14}} onClick={()=>post('/platform/resources',resForm)}>Save allocation</button>
      <div style={{marginTop:18}}><T rows={resources} cols={['id','resourceName','role','status','allocationPercent']} /></div>
    </div>}
  </div>;
}
