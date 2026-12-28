import React,{useEffect,useState} from 'react';
import {Link,useLocation,useNavigate,useSearchParams} from 'react-router-dom';
import {useAuth} from './auth';
import {request,money,time,dateLabel,busLabel,duration,tomorrow} from './api';
import {ErrorBox,Field,Loading,Empty,SearchForm} from './components';

export function Home(){
  const popular=[['Vijayawada','Hyderabad','A comfortable overnight or daytime journey'],['Hyderabad','Vijayawada','Travel back at a time that suits you'],['Vijayawada','Visakhapatnam','Coastal routes and comfortable coaches']];
  return <main className="home">
    <section className="hero"><div className="wrap"><div className="hero-copy"><span className="kicker"><span className="signal"/> YOUR JOURNEY, YOUR WAY</span><h1>Good journeys<br/>start here.</h1><p>Find a coach, choose your seat and book your next bus trip in a few simple steps.</p></div><div className="journey-art" aria-hidden="true"><div className="art-line"><span>Vijayawada</span><i/><span>Hyderabad</span></div><div className="art-bus"><div className="bus-windows"><i/><i/><i/><i/></div><div className="bus-stripe"/><div className="bus-wheel first"/><div className="bus-wheel last"/></div></div><SearchForm/></div></section>
    <section className="wrap routes-section"><div className="section-title"><div><h2>Popular journeys</h2><p>Start with one of these frequently travelled routes.</p></div></div>
    <div className="route-grid">{popular.map(([origin,destination,description])=><Link className="route-card" key={origin+destination} to={'/search?'+new URLSearchParams({origin,destination,date:tomorrow()})}><div className="route-visual"><span>{origin.slice(0,3).toUpperCase()}</span><span className="route-dash">··········→</span><span>{destination.slice(0,3).toUpperCase()}</span></div><h3>{origin} to {destination}</h3><p>{description}</p><span className="route-link">Explore buses →</span></Link>)}</div></section>
    <section className="wrap how-section"><h2>Everything you need for the road</h2><div className="feature-grid"><div><h3>Choose your seat</h3><p>See the current seat layout, availability and price before reserving.</p></div><div><h3>Manage your trips</h3><p>View your booking history, download tickets and cancel eligible reservations.</p></div><div><h3>Stay informed</h3><p>Get booking and cancellation updates in your account.</p></div></div></section>
  </main>;
}
export function LoginPage({register=false}){
  const {user,login}=useAuth();const navigate=useNavigate();const location=useLocation();const [form,setForm]=useState({name:'',email:'',phone:'',password:''});
  const [error,setError]=useState(null),[busy,setBusy]=useState(false),[show,setShow]=useState(false);
  useEffect(()=>{if(user)navigate(user.role==='ADMIN'?'/admin':'/',{replace:true})},[user,navigate]);
  const change=e=>setForm({...form,[e.target.name]:e.target.value});
  async function submit(e){e.preventDefault();setError(null);setBusy(true);try{
    const data=await request('/auth/'+(register?'register':'login'),{method:'POST',body:register?form:{email:form.email,password:form.password}});
    login(data);navigate(data.role==='ADMIN'?'/admin':(location.state?.from||'/'),{replace:true});
  }catch(e){setError(e)}finally{setBusy(false)}}
  return <main className="auth-page"><div className="auth-side"><span className="brand-icon large">W</span><h1>Every road<br/>has a next stop.</h1><p>Your trips, tickets and updates — all in one place.</p><div className="auth-trail">Vijayawada <span>················→</span> Hyderabad</div></div>
    <div className="auth-panel"><div className="auth-form"><span className="eyebrow">WAYLINE ACCOUNT</span><h1>{register?'Create your account':'Welcome back'}</h1><p className="muted">{register?'Sign up to reserve seats and manage your journeys.':'Sign in to continue to your reservations.'}</p>
      <form onSubmit={submit}>
      {register&&<Field label="Full name" error={error?.fields?.name}><input name="name" required maxLength={120} value={form.name} onChange={change} placeholder="Your name"/></Field>}
      <Field label="Email address" error={error?.fields?.email}><input type="email" name="email" required value={form.email} onChange={change} placeholder="you@example.com"/></Field>
      {register&&<Field label="Mobile number" error={error?.fields?.phone}><input type="tel" name="phone" required pattern="[+0-9][0-9]{9,14}" value={form.phone} onChange={change} placeholder="10 digit mobile number"/></Field>}
      <Field label="Password" error={error?.fields?.password}><div className="password-wrap"><input type={show?'text':'password'} name="password" required minLength={register?8:1} maxLength={64} value={form.password} onChange={change} placeholder={register?'At least 8 characters':'Your password'}/><button type="button" onClick={()=>setShow(!show)}>{show?'Hide':'Show'}</button></div></Field>
      <ErrorBox error={error}/><button className="button primary full" disabled={busy}>{busy?'Please wait…':register?'Create account':'Sign in'}</button>
      </form><p className="auth-switch">{register?'Already registered?':'New to Wayline?'} <Link to={register?'/login':'/register'} state={location.state}>{register?'Sign in':'Create an account'}</Link></p></div></div></main>;
}
export function SearchPage(){
  const [params]=useSearchParams();const query=params.toString();
  const origin=params.get('origin')||'',destination=params.get('destination')||'',date=params.get('date')||tomorrow();
  const [results,setResults]=useState([]),[availability,setAvailability]=useState({}),[busy,setBusy]=useState(true),[error,setError]=useState(null);
  const [sort,setSort]=useState('departure'),[filter,setFilter]=useState('all');
  useEffect(()=>{let active=true;setBusy(true);setError(null);setAvailability({});request('/routes/search?'+new URLSearchParams({origin,destination,date})).then(data=>{
      if(!active)return;setResults(data);setBusy(false);data.forEach(t=>request('/bookings/seats?scheduleId='+t.id).then(map=>{if(active)setAvailability(prev=>({...prev,[t.id]:map.capacity-map.occupied.length}))}).catch(()=>{}));
    }).catch(e=>{if(active){setError(e);setBusy(false)}});return()=>{active=false}},[query]);
  const filtered=results.filter(t=>filter==='all'||t.busType===filter).sort((a,b)=>sort==='fare'?a.fare-b.fare:sort==='duration'?new Date(a.arrival)-new Date(a.departure)-(new Date(b.arrival)-new Date(b.departure)):a.departure.localeCompare(b.departure));
  return <main className="wrap page"><Link to="/" className="back">← Back to home</Link><div className="search-top"><SearchForm key={query} initial={{origin,destination,date}} compact/></div>
    <div className="section-title search-title"><div><h1>{origin} <span className="muted">→</span> {destination}</h1><p>{dateLabel(date+'T12:00:00')} · {results.length} buses found</p></div><label className="sort-label">Sort by <select value={sort} onChange={e=>setSort(e.target.value)}><option value="departure">Departure time</option><option value="fare">Lowest fare</option><option value="duration">Shortest journey</option></select></label></div>
    <div className="filters">{[['all','All buses'],['AC_SEATER','AC seater'],['NON_AC_SEATER','Non-AC'],['AC_SLEEPER','Sleeper']].map(([key,label])=><button key={key} className={filter===key?'chip active':'chip'} onClick={()=>setFilter(key)}>{label}</button>)}</div>
    <ErrorBox error={error}/>{busy?<Loading>Searching available buses…</Loading>:!error&&(!filtered.length?<Empty title="No buses found" description="Try a different date, route or bus type."/>:<div className="result-list">{filtered.map(t=><article className="result-card" key={t.id}><div className="operator"><div className="operator-logo">{t.operatorName.slice(0,2).toUpperCase()}</div><div><h3>{t.operatorName}</h3><p>{busLabel(t.busType)} · {t.busRegistration}</p></div></div>
      <div className="result-time"><div><b>{time(t.departure)}</b><span>{t.boardingPoint}</span></div><div className="duration"><span>{duration(t.departure,t.arrival)}</span><span className="duration-line">─────●</span></div><div><b>{time(t.arrival)}</b><span>{t.droppingPoint}</span></div></div>
      <div className="result-price"><span>per seat</span><b>{money(t.fare)}</b><span className="availability">{availability[t.id]===undefined?'Check seats':availability[t.id]+' seats available'}</span></div>
      <Link className="button primary" to={'/trip/'+t.id}>Select seats →</Link>
    </article>)}</div>)}
  </main>;
}
