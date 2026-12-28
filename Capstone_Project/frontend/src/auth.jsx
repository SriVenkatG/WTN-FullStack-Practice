import React,{createContext,useContext,useEffect,useState} from 'react';
import {Navigate,useLocation} from 'react-router-dom';
import {setApiSession} from './api';
const Context=createContext(null);
function initial(){
  try{const value=JSON.parse(sessionStorage.getItem('wayline-session')||'null');if(value?.token){setApiSession(value);return value;}}catch{}
  return null;
}
export function AuthProvider({children}){
  const [user,setUser]=useState(initial);
  function login(session){setApiSession(session);sessionStorage.setItem('wayline-session',JSON.stringify(session));setUser(session);}
  function logout(){setApiSession(null);sessionStorage.removeItem('wayline-session');setUser(null);}
  useEffect(()=>{const expired=()=>logout();window.addEventListener('wayline-session-expired',expired);return()=>window.removeEventListener('wayline-session-expired',expired)},[]);
  return <Context.Provider value={{user,login,logout}}>{children}</Context.Provider>;
}
export const useAuth=()=>useContext(Context);
export function Protected({children,role}){
  const {user}=useAuth();const location=useLocation();
  if(!user)return <Navigate to="/login" state={{from:location.pathname+location.search}} replace/>;
  if(role&&user.role!==role)return <Navigate to={user.role==='ADMIN'?'/admin':'/'} replace/>;
  return children;
}
