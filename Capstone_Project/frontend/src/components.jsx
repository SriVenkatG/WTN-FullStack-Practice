import React,{useState,useEffect} from 'react';
import {Link,NavLink,useNavigate,useLocation} from 'react-router-dom';
import {useAuth} from './auth';
import {request,money,time,dateLabel,busLabel,duration,today,tomorrow} from './api';

export function Header(){
  const {user,logout}=useAuth();const navigate=useNavigate();const [menu,setMenu]=useState(false);
  return <header className="site-header"><div className="nav-shell">
    <Link className="brand" to={user?.role==='ADMIN'?'/admin':'/'}><span className="brand-icon">W</span><span>wayline<span className="brand-period">.</span></span></Link>
    <button className="mobile-menu" onClick={()=>setMenu(!menu)} aria-label="Toggle navigation">☰</button>
    <nav className={menu?'nav open':'nav'} onClick={()=>setMenu(false)}>
      {user?.role==='ADMIN'? <NavLink to="/admin">Operations</NavLink>:<><NavLink to="/" end>Find a bus</NavLink>{user&&<><NavLink to="/trips">My trips</NavLink><NavLink to="/notifications">Notifications</NavLink></>}</>}
    </nav>
    <div className="account-actions">{user?<><Link className="account-name" to={user.role==='ADMIN'?'/admin':'/profile'}><span className="avatar">{user.name?.[0]?.toUpperCase()}</span><span>{user.name?.split(' ')[0]}</span></Link><button className="text-button" onClick={()=>{logout();navigate('/')}}>Sign out</button></>:<><Link className="text-button" to="/login">Sign in</Link><Link className="button primary small" to="/register">Create account</Link></>}</div>
  </div></header>;
}
export function Footer(){return <footer className="site-footer"><div><Link className="brand footer-brand" to="/">wayline<span className="brand-period">.</span></Link><p>Plan a trip. Reserve a seat. Travel with confidence.</p></div><span>Bus reservation system · All times IST</span></footer>}
export function ErrorBox({error}){return error?<div className="message error" role="alert">{typeof error==='string'?error:error.message}</div>:null}
export function Success({children}){return children?<div className="message success" role="status">{children}</div>:null}
export function Loading({children='Loading…'}){return <div className="loading" role="status"><span className="spinner"/>{children}</div>}
export function Empty({title,description,action}){return <div className="empty"><div className="empty-icon">—</div><h3>{title}</h3><p>{description}</p>{action}</div>}
export function Status({status}){return <span className={'status '+status?.toLowerCase()}>{status?.replaceAll('_',' ')}</span>}
export function Field({label,children,error}){return <label className="field"><span>{label}</span>{children}{error&&<small className="field-error">{error}</small>}</label>}
export function SearchForm({initial,compact=false}){
  const navigate=useNavigate();const [cities,setCities]=useState(['Vijayawada','Hyderabad','Visakhapatnam','Bengaluru','Chennai']);
  const [form,setForm]=useState({origin:initial?.origin||'Vijayawada',destination:initial?.destination||'Hyderabad',date:initial?.date||tomorrow()});
  const [error,setError]=useState('');
  useEffect(()=>{request('/routes/cities').then(list=>{if(list.length)setCities(list)}).catch(()=>{});},[]);
  const change=(key,value)=>setForm({...form,[key]:value});
  function submit(e){e.preventDefault();setError('');if(form.origin.trim().toLowerCase()===form.destination.trim().toLowerCase()){setError('Choose two different cities.');return;}navigate('/search?'+new URLSearchParams(form).toString());}
  return <form className={'search-form '+(compact?'compact':'')} onSubmit={submit}>
    <div className="search-fields"><Field label="Leaving from"><input required list="city-options" value={form.origin} onChange={e=>change('origin',e.target.value)} placeholder="Enter city"/></Field>
    <button type="button" className="swap" aria-label="Swap origin and destination" onClick={()=>setForm({...form,origin:form.destination,destination:form.origin})}>⇄</button>
    <Field label="Going to"><input required list="city-options" value={form.destination} onChange={e=>change('destination',e.target.value)} placeholder="Enter city"/></Field>
    <Field label="Travel date"><input required type="date" min={today()} value={form.date} onChange={e=>change('date',e.target.value)}/></Field>
    <button type="submit" className="button primary search-button">Search buses <span>→</span></button></div>
    <datalist id="city-options">{cities.map(c=><option key={c} value={c}/>)}</datalist><ErrorBox error={error}/>
  </form>;
}
export function TripSummary({trip,children}){
  return <div className="card summary">
    <div className="eyebrow">JOURNEY DETAILS</div><h3>{trip.origin} <span className="muted">→</span> {trip.destination}</h3>
    <p className="muted">{trip.operatorName} · {busLabel(trip.busType)}</p>
    <div className="timeline"><div><b>{time(trip.departure)}</b><span>{dateLabel(trip.departure)}</span><strong>{trip.boardingPoint}</strong></div><div className="timeline-line"><span>{duration(trip.departure,trip.arrival)}</span></div><div><b>{time(trip.arrival)}</b><span>{dateLabel(trip.arrival)}</span><strong>{trip.droppingPoint}</strong></div></div>
    {children}
  </div>;
}
export function PriceSummary({fare,seats,total}){return <div className="price-summary"><div><span>Seat fare × {seats.length}</span><b>{money(fare*seats.length)}</b></div><div><span>Service charge</span><b>{money(0)}</b></div><div className="total"><strong>Total amount</strong><strong>{money(total??fare*seats.length)}</strong></div></div>}
