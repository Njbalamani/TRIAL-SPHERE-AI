
import React from 'react';

export default class ErrorBoundary extends React.Component<{children:React.ReactNode},{error:any}> {
  constructor(props:any){ super(props); this.state={error:null}; }
  static getDerivedStateFromError(error:any){ return {error}; }
  componentDidCatch(error:any, info:any){ console.error('UI error', error, info); }
  render(){
    if (this.state.error) return <div style={{minHeight:'100vh',display:'flex',alignItems:'center',justifyContent:'center',padding:24}}>
      <div className="card" style={{maxWidth:720,padding:28}}>
        <div className="section-kicker">Application Error</div>
        <h2 style={{fontSize:28,marginBottom:10}}>Something went wrong.</h2>
        <p className="muted" style={{marginBottom:16}}>The page hit an unexpected error. You can reload or return to the workspace.</p>
        <pre style={{whiteSpace:'pre-wrap',color:'#ffb3b3',fontSize:12,background:'rgba(0,0,0,0.2)',padding:12,borderRadius:10}}>{String(this.state.error?.message||this.state.error)}</pre>
        <div style={{display:'flex',gap:10,marginTop:16}}><button className="btn btn-primary" onClick={()=>window.location.reload()}>Reload</button><a className="btn btn-ghost" href="/">Go home</a></div>
      </div>
    </div>;
    return this.props.children;
  }
}
