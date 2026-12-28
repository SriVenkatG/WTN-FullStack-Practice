import {createContext,useContext,useState} from 'react';
import {Navigate,Outlet} from 'react-router-dom';
const AuthContext=createContext(null);
export function AuthProvider({children}){
 const [user,setUser]=useState(null);
 return <AuthContext.Provider value={{user,login:name=>setUser(name),logout:()=>setUser(null)}}>{children}</AuthContext.Provider>
}
export const useAuth=()=>useContext(AuthContext);
export function Protected(){const {user}=useAuth();return user?<Outlet/>:<Navigate to="/login" replace/>}
export function Login(){const {user,login,logout}=useAuth();const [name,setName]=useState('');return <section><h2>Practice login</h2>{user?<><p>Signed in as {user}</p><button onClick={logout}>Log out</button></>:<form onSubmit={e=>{e.preventDefault();if(name.trim())login(name.trim())}}><label>Name <input value={name} onChange={e=>setName(e.target.value)} required/></label><button>Sign in</button></form>}<p>Context demonstration only, not real authentication.</p></section>}
