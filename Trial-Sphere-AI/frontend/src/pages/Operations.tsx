import { useEffect, useState } from 'react';
import api from '../api/client';

type TabKey='campaigns'|'supplies'|'quality'|'risks'|'queries'|'budgets'|'tasks'|'training'|'integrations'|'workflows'|'notifications';
const tabs: {k:TabKey; label:string; path:string}[] = [
  {k:'campaigns',label:'Recruitment',path:'/ops/campaigns'},
  {k:'supplies',label:'Supply',path:'/ops/supplies'},
  {k:'quality',label:'Quality/CAPA',path:'/ops/quality-events'},
  {k:'risks',label:'Risk Monitoring',path:'/ops/risks'},
  {k:'queries',label:'Data Queries',path:'/ops/queries'},
  {k:'budgets',label:'Finance',path:'/ops/budgets'},
  {k:'tasks',label:'Collaboration',path:'/ops/tasks'},
  {k:'training',label:'Training',path:'/ops/training'},
  {k:'integrations',label:'Integrations',path:'/ops/integrations'},
  {k:'workflows',label:'Automation',path:'/ops/workflows'},
  {k:'notifications',label:'Notifications',path:'/ops/notifications'},
];

const templates: Record<TabKey, any> = {
  campaigns:{name:'New outreach campaign',channel:'DIGITAL',status:'PLANNED',targetEnrollments:25,actualEnrollments:0,notes:''},
  supplies:{itemName:'Investigational kit',lotNumber:'LOT-NEW',status:'AVAILABLE',quantity:10,storageCondition:'2-8C',notes:''},
  quality:{title:'New quality event',category:'QUALITY_ISSUE',severity:'MEDIUM',status:'OPEN',rootCause:'',correctiveAction:'',preventiveAction:'',ownerName:''},
  risks:{riskType:'Operational risk',severity:'MEDIUM',status:'OPEN',probability:3,impact:3,mitigationPlan:'',notes:''},
  queries:{question:'Data query question',status:'OPEN',priority:'MEDIUM',assignedTo:'Data Manager',response:''},
  budgets:{category:'Site cost',plannedAmount:1000,actualAmount:0,currency:'USD',status:'PLANNED',notes:''},
  tasks:{title:'New task',description:'',assignedTo:'',priority:'MEDIUM',status:'OPEN'},
  training:{staffName:'Staff member',role:'COORDINATOR',trainingName:'Protocol training',provider:'Internal',status:'ASSIGNED',score:0},
  integrations:{providerName:'New integration',integrationType:'EDC',baseUrl:'',status:'CONFIGURED',configNote:'Provide base URL/credentials in secure config before testing.'},
  workflows:{name:'New workflow rule',triggerType:'QUERY_OPEN',actionType:'NOTIFY',conditionText:'',active:true},
  notifications:{title:'Manual notice',message:'',severity:'INFO',audienceRole:'STUDY_MANAGER'}
};

function Field({label, value, onChange, type='text'}:any){
  return <label style={{display:'flex',flexDirection:'column',gap:6,fontSize:13,color:'#b7ccd2'}}>
    {label}
    <input className="input" type={type} value={value??''} onChange={e=>onChange(type==='number'?Number(e.target.value):e.target.value)} />
  </label>;
}
function Select({label,value,onChange,options}:any){
  return <label style={{display:'flex',flexDirection:'column',gap:6,fontSize:13,color:'#b7ccd2'}}>{label}
    <select className="input" value={value??''} onChange={e=>onChange(e.target.value)}>{options.map((o:string)=><option key={o} value={o}>{o}</option>)}</select>
  </label>;
}

export default function Operations(){
  const [tab,setTab]=useState<TabKey>('campaigns');
  const [rows,setRows]=useState<any[]>([]);
  const [form,setForm]=useState<any>(templates.campaigns);
  const [msg,setMsg]=useState(''); const [err,setErr]=useState(''); const [loading,setLoading]=useState(false);
  const current = tabs.find(t=>t.k===tab)!;
  const load=async(t:TabKey=tab)=>{ setLoading(true); setErr(''); try{ const d=await api(tabs.find(x=>x.k===t)!.path); setRows(Array.isArray(d)?d:[]);} catch(e:any){ setErr(e.message);} finally{ setLoading(false);} };
  useEffect(()=>{ setForm(templates[tab]); load(tab); },[tab]);
  const save=async()=>{ setErr(''); setMsg(''); try{
    if(tab==='notifications'){ await api.get('/ops/notifications', {method:'POST', body: JSON.stringify(form)}).catch(()=>null); setMsg('Notifications are created by workflows/system events; local note not persisted as create endpoint.'); }
    else { await api(current.path, {method:'POST', body: JSON.stringify(form)}); setMsg('Saved.'); }
    setForm(templates[tab]); await load(tab);
  } catch(e:any){ setErr(e?.response?.data?.message||e.message); } };
  const runAction=async(url:string)=>{ setErr(''); setMsg(''); try{ const r=await api.post(url); setMsg(typeof r.data==='string'?r.data:JSON.stringify(r.data)); await load(tab);} catch(e:any){ setErr(e?.response?.data?.message||e.message);} };
  const renderForm=()=>{
    const set=(k:string,v:any)=>setForm((f:any)=>({...f,[k]:v}));
    switch(tab){
      case 'campaigns': return <div className="grid-4">{Field({label:'Name',value:form.name,onChange:(v:any)=>set('name',v)})}{Select({label:'Channel',value:form.channel,onChange:(v:any)=>set('channel',v),options:['DIGITAL','SITE','REFERRAL','COMMUNITY','OTHER']})}{Select({label:'Status',value:form.status,onChange:(v:any)=>set('status',v),options:['PLANNED','ACTIVE','PAUSED','COMPLETED']})}{Field({label:'Target enrollments',type:'number',value:form.targetEnrollments,onChange:(v:any)=>set('targetEnrollments',v)})}{Field({label:'Actual enrollments',type:'number',value:form.actualEnrollments,onChange:(v:any)=>set('actualEnrollments',v)})}{Field({label:'Notes',value:form.notes,onChange:(v:any)=>set('notes',v)})}</div>;
      case 'supplies': return <div className="grid-4">{Field({label:'Item name',value:form.itemName,onChange:(v:any)=>set('itemName',v)})}{Field({label:'Lot number',value:form.lotNumber,onChange:(v:any)=>set('lotNumber',v)})}{Select({label:'Status',value:form.status,onChange:(v:any)=>set('status',v),options:['AVAILABLE','ALLOCATED','SHIPPED','RECEIVED','QUARANTINED','EXPIRED']})}{Field({label:'Quantity',type:'number',value:form.quantity,onChange:(v:any)=>set('quantity',v)})}{Field({label:'Storage condition',value:form.storageCondition,onChange:(v:any)=>set('storageCondition',v)})}{Field({label:'Notes',value:form.notes,onChange:(v:any)=>set('notes',v)})}</div>;
      case 'quality': return <div className="grid-4">{Field({label:'Title',value:form.title,onChange:(v:any)=>set('title',v)})}{Select({label:'Category',value:form.category,onChange:(v:any)=>set('category',v),options:['QUALITY_ISSUE','CAPA','AUDIT_FINDING']})}{Select({label:'Severity',value:form.severity,onChange:(v:any)=>set('severity',v),options:['LOW','MEDIUM','HIGH','CRITICAL']})}{Select({label:'Status',value:form.status,onChange:(v:any)=>set('status',v),options:['OPEN','IN_REVIEW','CLOSED']})}{Field({label:'Owner',value:form.ownerName,onChange:(v:any)=>set('ownerName',v)})}{Field({label:'Root cause',value:form.rootCause,onChange:(v:any)=>set('rootCause',v)})}{Field({label:'Corrective action',value:form.correctiveAction,onChange:(v:any)=>set('correctiveAction',v)})}{Field({label:'Preventive action',value:form.preventiveAction,onChange:(v:any)=>set('preventiveAction',v)})}</div>;
      case 'risks': return <div className="grid-4">{Field({label:'Risk type',value:form.riskType,onChange:(v:any)=>set('riskType',v)})}{Select({label:'Severity',value:form.severity,onChange:(v:any)=>set('severity',v),options:['LOW','MEDIUM','HIGH','CRITICAL']})}{Select({label:'Status',value:form.status,onChange:(v:any)=>set('status',v),options:['OPEN','MITIGATING','CLOSED']})}{Field({label:'Probability (1-5)',type:'number',value:form.probability,onChange:(v:any)=>set('probability',v)})}{Field({label:'Impact (1-5)',type:'number',value:form.impact,onChange:(v:any)=>set('impact',v)})}{Field({label:'Mitigation plan',value:form.mitigationPlan,onChange:(v:any)=>set('mitigationPlan',v)})}</div>;
      case 'queries': return <div className="grid-4">{Field({label:'Question',value:form.question,onChange:(v:any)=>set('question',v)})}{Select({label:'Status',value:form.status,onChange:(v:any)=>set('status',v),options:['OPEN','ANSWERED','CLOSED','CANCELLED']})}{Select({label:'Priority',value:form.priority,onChange:(v:any)=>set('priority',v),options:['LOW','MEDIUM','HIGH']})}{Field({label:'Assigned to',value:form.assignedTo,onChange:(v:any)=>set('assignedTo',v)})}{Field({label:'Response',value:form.response,onChange:(v:any)=>set('response',v)})}</div>;
      case 'budgets': return <div className="grid-4">{Field({label:'Category',value:form.category,onChange:(v:any)=>set('category',v)})}{Field({label:'Planned amount',type:'number',value:form.plannedAmount,onChange:(v:any)=>set('plannedAmount',v)})}{Field({label:'Actual amount',type:'number',value:form.actualAmount,onChange:(v:any)=>set('actualAmount',v)})}{Field({label:'Currency',value:form.currency,onChange:(v:any)=>set('currency',v)})}{Select({label:'Status',value:form.status,onChange:(v:any)=>set('status',v),options:['PLANNED','APPROVED','INCURRED','PAID']})}{Field({label:'Notes',value:form.notes,onChange:(v:any)=>set('notes',v)})}</div>;
      case 'tasks': return <div className="grid-4">{Field({label:'Title',value:form.title,onChange:(v:any)=>set('title',v)})}{Field({label:'Assigned to',value:form.assignedTo,onChange:(v:any)=>set('assignedTo',v)})}{Select({label:'Priority',value:form.priority,onChange:(v:any)=>set('priority',v),options:['LOW','MEDIUM','HIGH']})}{Select({label:'Status',value:form.status,onChange:(v:any)=>set('status',v),options:['OPEN','IN_PROGRESS','DONE','BLOCKED']})}{Field({label:'Description',value:form.description,onChange:(v:any)=>set('description',v)})}</div>;
      case 'training': return <div className="grid-4">{Field({label:'Staff name',value:form.staffName,onChange:(v:any)=>set('staffName',v)})}{Field({label:'Role',value:form.role,onChange:(v:any)=>set('role',v)})}{Field({label:'Training name',value:form.trainingName,onChange:(v:any)=>set('trainingName',v)})}{Field({label:'Provider',value:form.provider,onChange:(v:any)=>set('provider',v)})}{Select({label:'Status',value:form.status,onChange:(v:any)=>set('status',v),options:['ASSIGNED','IN_PROGRESS','COMPLETED','EXPIRED']})}{Field({label:'Score',type:'number',value:form.score,onChange:(v:any)=>set('score',v)})}</div>;
      case 'integrations': return <div className="grid-4">{Field({label:'Provider name',value:form.providerName,onChange:(v:any)=>set('providerName',v)})}{Select({label:'Type',value:form.integrationType,onChange:(v:any)=>set('integrationType',v),options:['EDC','CTMS','eTMF','LAB','NOTIFICATION','WEBHOOK']})}{Field({label:'Base URL (optional)',value:form.baseUrl,onChange:(v:any)=>set('baseUrl',v)})}{Select({label:'Status',value:form.status,onChange:(v:any)=>set('status',v),options:['CONFIGURED','CONNECTED','ERROR','DISABLED']})}{Field({label:'Config note (no secrets)',value:form.configNote,onChange:(v:any)=>set('configNote',v)})}</div>;
      case 'workflows': return <div className="grid-4">{Field({label:'Name',value:form.name,onChange:(v:any)=>set('name',v)})}{Select({label:'Trigger',value:form.triggerType,onChange:(v:any)=>set('triggerType',v),options:['MILESTONE_OVERDUE','QUERY_OPEN','SAFETY_EVENT','VISIT_PENDING','DOCUMENT_EXPIRING']})}{Select({label:'Action',value:form.actionType,onChange:(v:any)=>set('actionType',v),options:['NOTIFY','CREATE_TASK','ESCALATE']})}{Field({label:'Condition',value:form.conditionText,onChange:(v:any)=>set('conditionText',v)})}</div>;
      case 'notifications': return <div className="muted">Notifications are generated from workflow runs and system events. Use Workflow tab to run rules.</div>;
    }
  };
  const cols = rows[0] ? Object.keys(rows[0]).filter(k=>!['notes','description','message','rootCause','correctiveAction','preventiveAction','mitigationPlan','conditionText','configNote'].includes(k)).slice(0,8) : [];
  return <div>
    <div className="page-head"><div><div className="section-kicker">Enterprise Operations</div><h1 className="page-title">Operations Hub</h1><p className="page-sub">Real module workflows backed by TrialSphere APIs and database persistence.</p></div><button className="btn btn-ghost" onClick={()=>load()}>Refresh</button></div>
    <div style={{display:'flex',gap:8,flexWrap:'wrap',marginBottom:18}}>
      {tabs.map(t=><button key={t.k} className={`btn ${tab===t.k?'btn-primary':'btn-ghost'}`} style={{padding:'9px 14px'}} onClick={()=>setTab(t.k)}>{t.label}</button>)}
    </div>
    {msg && <div className="card" style={{padding:12,marginBottom:12,color:'#8ff2e8'}}>{msg}</div>}
    {err && <div className="card" style={{padding:12,marginBottom:12,color:'#ffb3b3'}}>{err}</div>}
    <div className="card" style={{padding:20,marginBottom:18}}>
      <div style={{display:'flex',justifyContent:'space-between',alignItems:'center',marginBottom:14}}>
        <h3 style={{fontSize:18}}>{current.label}</h3>
        <div style={{display:'flex',gap:8}}>
          {tab==='workflows' && <button className="btn btn-ghost" onClick={()=>runAction('/ops/workflows/run')}>Run rules now</button>}
          {tab==='risks' && <a className="btn btn-ghost" href="/api/reports/risks.csv" target="_blank" rel="noreferrer">Export CSV</a>}
          {tab==='queries' && <a className="btn btn-ghost" href="/api/reports/queries.csv" target="_blank" rel="noreferrer">Export CSV</a>}
          {tab!=='notifications' && <button className="btn btn-primary" onClick={save}>Save record</button>}
        </div>
      </div>
      {renderForm()}
      {tab==='integrations' && <p className="muted" style={{marginTop:12,fontSize:12}}>Connectivity test uses the configured Base URL. Missing URL/credentials are reported as configuration required; no fake "connected" status.</p>}
    </div>
    <div className="card" style={{padding:20}}>
      <div style={{display:'flex',justifyContent:'space-between',alignItems:'center',marginBottom:12}}>
        <h3 style={{fontSize:18}}>Records</h3><span className="muted">{loading?'Loading...':`${rows.length} record(s)`}</span>
      </div>
      <div style={{overflowX:'auto'}}>
        <table className="table" style={{width:'100%',borderCollapse:'collapse'}}>
          <thead><tr>{cols.map(c=><th key={c} style={{textAlign:'left',padding:'10px 8px',color:'#8faab3',fontSize:12,borderBottom:'1px solid var(--line)'}}>{c}</th>)}{tab==='integrations'&&<th style={{padding:'10px 8px',color:'#8faab3',fontSize:12,borderBottom:'1px solid var(--line)'}}>action</th>}</tr></thead>
          <tbody>
            {rows.map((r:any,i:number)=><tr key={r.id??i}>
              {cols.map(c=><td key={c} style={{padding:'10px 8px',borderBottom:'1px solid var(--line)',fontSize:13,color:'#d7e7ea',verticalAlign:'top'}}>{typeof r[c]==='object'? (r[c]?.name || r[c]?.title || r[c]?.code || r[c]?.id || '-') : String(r[c]??'-')}</td>)}
              {tab==='integrations'&&<td style={{padding:'10px 8px',borderBottom:'1px solid var(--line)'}}><button className="btn btn-ghost" style={{padding:'6px 10px'}} onClick={()=>runAction(`/ops/integrations/${r.id}/test`)}>Test</button></td>}
            </tr>)}
            {!rows.length && <tr><td colSpan={cols.length+(tab==='integrations'?1:0)} style={{padding:16}} className="muted">No records yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  </div>;
}
