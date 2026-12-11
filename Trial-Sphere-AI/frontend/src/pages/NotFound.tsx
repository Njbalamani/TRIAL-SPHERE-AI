
import { Link } from 'react-router-dom';
export default function NotFound(){
  return <div style={{minHeight:'100vh',display:'flex',alignItems:'center',justifyContent:'center',padding:24}}>
    <div className="card" style={{maxWidth:640,padding:32,textAlign:'center'}}>
      <div className="section-kicker" style={{justifyContent:'center'}}>404</div>
      <h1 style={{fontSize:40,marginBottom:10}}>Page not found</h1>
      <p className="muted" style={{marginBottom:20}}>The page you requested does not exist or was moved.</p>
      <div style={{display:'flex',gap:10,justifyContent:'center'}}><Link to="/" className="btn btn-primary">Go home</Link><Link to="/app" className="btn btn-ghost">Open workspace</Link></div>
    </div>
  </div>;
}
