import { Routes, Route, Navigate } from 'react-router-dom';
import Landing from './pages/Landing';
import Login from './pages/Login';
import Register from './pages/Register';
import AppLayout from './components/AppLayout';
import Dashboard from './pages/Dashboard';
import Studies from './pages/Studies';
import Sites from './pages/Sites';
import Participants from './pages/Participants';
import Visits from './pages/Visits';
import Safety from './pages/Safety';
import Documents from './pages/Documents';
import Analytics from './pages/Analytics';
import AuditPage from './pages/AuditPage';
import IntelligenceCenter from './pages/IntelligenceCenter';
import Operations from './pages/Operations';
import Platform from './pages/Platform';
import NotFound from './pages/NotFound';
import { useAuth } from './context/AuthContext';

function Protected({children}:{children:JSX.Element}){
  const {user, loading} = useAuth();
  if (loading) return <div style={{minHeight:'100vh',display:'flex',alignItems:'center',justifyContent:'center',color:'#9bb5bf'}}>Loading...</div>;
  if (!user) return <Navigate to="/login" replace />;
  return children;
}

export default function App(){
  return (
    <Routes>
      <Route path="/" element={<Landing/>} />
      <Route path="/login" element={<Login/>} />
      <Route path="/register" element={<Register/>} />
      <Route path="/app" element={<Protected><AppLayout/></Protected>}>
        <Route index element={<Dashboard/>} />
        <Route path="studies" element={<Studies/>} />
        <Route path="sites" element={<Sites/>} />
        <Route path="participants" element={<Participants/>} />
        <Route path="visits" element={<Visits/>} />
        <Route path="safety" element={<Safety/>} />
        <Route path="documents" element={<Documents/>} />
        <Route path="analytics" element={<Analytics/>} />
        <Route path="intelligence" element={<IntelligenceCenter/>} />
        <Route path="operations" element={<Operations/>} />
        <Route path="platform" element={<Platform/>} />
        <Route path="audit" element={<AuditPage/>} />
      </Route>
      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}
