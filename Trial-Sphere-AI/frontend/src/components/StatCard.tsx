
export default function StatCard({label,value,sub,icon,tone='teal'}:{label:string,value:any,sub?:string,icon?:any,tone?:'teal'|'blue'|'amber'|'rose'}){
  const colors:any={teal:['rgba(79,209,197,0.12)','rgba(79,209,197,0.25)','#7ae7d9'],blue:['rgba(106,169,255,0.12)','rgba(106,169,255,0.25)','#a9cbff'],amber:['rgba(242,196,109,0.12)','rgba(242,196,109,0.25)','#ffd88a'],rose:['rgba(255,138,138,0.12)','rgba(255,138,138,0.25)','#ffb3b3']};
  const c=colors[tone]; const Icon=icon;
  return <div className="card" style={{padding:22}}>
    <div style={{display:'flex',justifyContent:'space-between',alignItems:'flex-start',gap:12}}>
      <div><div style={{fontSize:12,color:'#9bb5bf',marginBottom:10,textTransform:'uppercase',letterSpacing:'0.06em'}}>{label}</div>
      <div style={{fontFamily:'Sora,sans-serif',fontSize:30,fontWeight:600}}>{value}</div>
      {sub && <div style={{marginTop:8,fontSize:12,color:'#9fc9bf'}}>{sub}</div>}</div>
      {Icon && <div style={{width:42,height:42,borderRadius:12,background:c[0],border:`1px solid ${c[1]}`,display:'flex',alignItems:'center',justifyContent:'center',color:c[2]}}><Icon size={18}/></div>}
    </div>
  </div>;
}
