import React, { createContext, useContext, useState, useEffect } from 'react';
import api from '../api/client';

export type User = { id:number; email:string; fullName:string; organizationName?:string; roles:string[]; token?:string };
type AuthCtx = { user: User|null; login:(email:string,password:string)=>Promise<void>; register:(p:any)=>Promise<void>; logout:()=>void; loading:boolean; };
const Ctx = createContext<AuthCtx>(null as any);
export const useAuth = () => useContext(Ctx);

export function AuthProvider({children}:{children:React.ReactNode}){
  const [user,setUser] = useState<User|null>(null);
  const [loading,setLoading] = useState(true);
  useEffect(()=>{ const raw = localStorage.getItem('ts_user'); const token = localStorage.getItem('ts_token');
    if (raw && token){ setUser(JSON.parse(raw)); api.get('/auth/me').then(r=>{ const u={...r.data, token}; setUser(u); localStorage.setItem('ts_user', JSON.stringify(u)); }).catch(()=>{ localStorage.removeItem('ts_token'); localStorage.removeItem('ts_user'); setUser(null); }).finally(()=>setLoading(false)); }
    else setLoading(false);
  },[]);
  const login = async (email:string,password:string)=>{
    const r = await api.post('/auth/login',{email,password});
    localStorage.setItem('ts_token', r.data.token); localStorage.setItem('ts_user', JSON.stringify(r.data)); setUser(r.data);
  };
  const register = async (p:any)=>{
    const r = await api.post('/auth/register', p);
    localStorage.setItem('ts_token', r.data.token); localStorage.setItem('ts_user', JSON.stringify(r.data)); setUser(r.data);
  };
  const logout = ()=>{ localStorage.removeItem('ts_token'); localStorage.removeItem('ts_user'); setUser(null); window.location.href='/'; };
  return <Ctx.Provider value={{user,login,register,logout,loading}}>{children}</Ctx.Provider>;
}
