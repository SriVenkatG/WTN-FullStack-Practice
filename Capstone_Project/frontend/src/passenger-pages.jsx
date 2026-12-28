import React,{useEffect,useState} from 'react';
import {Link,useNavigate,useParams,useLocation} from 'react-router-dom';
import {useAuth} from './auth';
import {request,money,time,dateLabel,busLabel,download} from './api';
import {ErrorBox,Success,Loading,Empty,Status,Field,TripSummary,PriceSummary} from './components';

export function SeatsPage(){
  const {id}=useParams();const navigate=useNavigate();const location=useLocation();const {user}=useAuth();
  const [data,setData]=useState(null),[seats,setSeats]=useState([]),[name,setName]=useState(user?.name||''),[busy,setBusy]=useState(false),[error,setError]=useState(null);
  function load(){request('/bookings/seats?scheduleId='+id).then(setData).catch(setError)}
  useEffect(()=>{load()},[id]);
  const toggle=n=>setSeats(old=>old.includes(n)?old.filter(s=>s!==n):old.length<6?[...old,n].sort((a,b)=>a-b):old);
  async function reserve(e){e.preventDefault();setError(null);if(!user){navigate('/login',{state:{from:location.pathname}});return;}if(!seats.length){setError('Select at least one available seat.');return;}setBusy(true);
    try{const ticket=await request('/bookings/holds',{method:'POST',body:{scheduleId:Number(id),seats,passengerName:name}});navigate('/checkout/'+ticket.reference);}
    catch(e){setError(e);if(e.status===409){setSeats([]);load();}}finally{setBusy(false)}}
  if(!data)return <main className="wrap page"><ErrorBox error={error}/>{!error&&<Loading>Loading seats…</Loading>}</main>;
  const trip=data.trip;
  return <main className="wrap page"><button className="back text-button" onClick={()=>navigate(-1)}>← Back to buses</button><div className="section-title"><div><h1>Choose your seats</h1><p>Select up to 6 seats. Your reservation will be held for 10 minutes.</p></div><span className="pill">{data.capacity-data.occupied.length} available</span></div>
    <div className="two-columns"><section className="card seat-card"><div className="seat-heading"><h2>Coach layout</h2><p>{busLabel(trip.busType)} · {trip.busRegistration}</p></div><div className="seat-legend"><span><i/>Available</span><span><i className="selected"/>Selected</span><span><i className="occupied"/>Reserved</span></div>
      <div className="coach"><div className="coach-front"><span>FRONT</span><span className="steering">◉</span></div><div className="seat-grid">
        {Array.from({length:data.capacity},(_,i)=>i+1).map(n=><button key={n} type="button" aria-label={'Seat '+n} aria-pressed={seats.includes(n)} disabled={data.occupied.includes(n)} className={'seat '+(seats.includes(n)?'selected':'')+(data.occupied.includes(n)?' occupied':'')} onClick={()=>toggle(n)}>{String(n).padStart(2,'0')}</button>)}
      </div></div><p className="muted seat-subtext">Seat layout is indicative of the selected coach.</p></section>
      <aside><TripSummary trip={trip}><div className="selected-line"><span>Selected seats</span><b>{seats.length?seats.join(', '):'None selected'}</b></div><PriceSummary fare={data.fare} seats={seats}/>
        <form onSubmit={reserve}>{user&&<Field label="Lead passenger name"><input required maxLength={120} value={name} onChange={e=>setName(e.target.value)}/></Field>}<ErrorBox error={error}/><button disabled={busy||!seats.length} className="button primary full">{busy?'Holding your seat…':user?'Continue to payment':'Sign in to reserve'} →</button></form>
        <p className="fine-print">Availability is checked again at reservation time.</p></TripSummary></aside>
    </div>
  </main>;
}
export function CheckoutPage(){
  const {reference}=useParams();const navigate=useNavigate();const [ticket,setTicket]=useState(null),[error,setError]=useState(null),[method,setMethod]=useState('UPI'),[busy,setBusy]=useState(false),[now,setNow]=useState(Date.now());
  useEffect(()=>{request('/bookings/'+reference).then(t=>{if(t.status!=='HELD'){navigate('/ticket/'+reference,{replace:true});return;}setTicket(t)}).catch(setError);let timer=setInterval(()=>setNow(Date.now()),1000);return()=>clearInterval(timer)},[reference,navigate]);
  async function pay(approve){setError(null);setBusy(true);try{const done=await request('/bookings/'+reference+'/pay',{method:'POST',body:{method,approve}});navigate('/ticket/'+done.reference,{replace:true});}catch(e){setError(e)}finally{setBusy(false)}}
  async function cancel(){if(!window.confirm('Release this reservation?'))return;setBusy(true);try{await request('/bookings/'+reference+'/cancel',{method:'POST'});navigate('/trips');}catch(e){setError(e)}finally{setBusy(false)}}
  if(!ticket)return <main className="wrap page"><ErrorBox error={error}/>{!error&&<Loading>Loading reservation…</Loading>}</main>;
  const remaining=Math.max(0,Math.ceil((Date.parse(ticket.expiresAt)-now)/1000));
  return <main className="wrap page"><div className="section-title"><div><h1>Complete your booking</h1><p>Reservation {ticket.reference}</p></div><div className={'timer '+(remaining<120?'urgent':'')}>Seat hold expires in {Math.floor(remaining/60)}:{String(remaining%60).padStart(2,'0')}</div></div>
    <div className="two-columns"><section className="card payment-card"><h2>Payment method</h2><p className="muted">Choose how you would like to pay.</p><div className="message info"><strong>Test payment mode</strong><br/>No real money is collected. Use the confirmation button to run a simulated secure transaction.</div>
      <div className="payment-options">{[['UPI','UPI','Pay using a UPI application'],['CARD','Credit / debit card','Simulated card payment'],['NET_BANKING','Net banking','Simulated bank transfer']].map(([key,label,body])=><label key={key} className={'payment-option '+(method===key?'selected':'')}><input type="radio" checked={method===key} name="payment" onChange={()=>setMethod(key)}/><span><b>{label}</b><small>{body}</small></span></label>)}</div>
      <ErrorBox error={error}/>{remaining===0?<div className="message error">The hold has expired. Return to search to reserve again.</div>:null}
      <button className="button primary full" disabled={busy||remaining===0} onClick={()=>pay(true)}>{busy?'Processing…':'Confirm test payment · '+money(ticket.total)}</button><button className="text-button decline-test" disabled={busy||remaining===0} onClick={()=>pay(false)}>Test a declined payment</button><button className="text-button danger-text" disabled={busy} onClick={cancel}>Release reservation</button>
    </section><TripSummary trip={ticket}><div className="selected-line"><span>Passenger</span><b>{ticket.passengerName}</b></div><div className="selected-line"><span>Seats</span><b>{ticket.seats.join(', ')}</b></div><PriceSummary fare={ticket.fare} seats={ticket.seats} total={ticket.total}/></TripSummary></div>
  </main>;
}
export function TicketPage(){
  const {reference}=useParams();const [ticket,setTicket]=useState(null),[error,setError]=useState(null),[busy,setBusy]=useState(false);
  useEffect(()=>{request('/bookings/'+reference).then(setTicket).catch(setError)},[reference]);
  async function pdf(){setBusy(true);try{download(await request('/bookings/'+reference+'/ticket'),reference+'.pdf')}catch(e){setError(e)}finally{setBusy(false)}}
  if(!ticket)return <main className="wrap page"><ErrorBox error={error}/>{!error&&<Loading/>}</main>;
  const confirmed=ticket.status==='CONFIRMED';
  return <main className="wrap page ticket-page"><div className="ticket-header"><span className={'check-circle '+(!confirmed?'neutral':'')}>{confirmed?'✓':'•'}</span><h1>{confirmed?'Your journey is booked!':ticket.status==='CANCELLED'?'Reservation cancelled':'Reservation details'}</h1><p>{confirmed?'Your seat is confirmed. Keep your e-ticket ready for boarding.': 'Review the current reservation information below.'}</p></div>
    <div className="ticket card"><div className="ticket-top"><span className="brand">wayline<span className="brand-period">.</span></span><Status status={ticket.status}/></div><div className="ticket-reference"><span>BOOKING REFERENCE</span><strong>{reference}</strong></div><TripSummary trip={ticket}/><div className="ticket-details"><div><span>Lead passenger</span><b>{ticket.passengerName}</b></div><div><span>Seat numbers</span><b>{ticket.seats.join(', ')}</b></div><div><span>Amount</span><b>{money(ticket.total)}</b></div><div><span>Payment reference</span><b>{ticket.transactionReference||'Not paid'}</b></div>{ticket.refundReference&&<div><span>Test refund</span><b>{ticket.refundReference}</b></div>}</div><div className="ticket-bottom"><p>Arrive at the boarding point at least 20 minutes before departure. All times IST.</p><ErrorBox error={error}/>{confirmed&&<button className="button primary full" onClick={pdf} disabled={busy}>{busy?'Downloading…':'Download e-ticket (PDF)'}</button>}<Link className="button secondary full" to="/trips">View booking history</Link></div></div>
  </main>;
}
export function TripsPage(){
  const [tickets,setTickets]=useState([]),[error,setError]=useState(null),[loading,setLoading]=useState(true),[filter,setFilter]=useState('ALL'),[busy,setBusy]=useState(''),[message,setMessage]=useState('');
  function load(){setLoading(true);request('/bookings/me').then(setTickets).catch(setError).finally(()=>setLoading(false))}
  useEffect(load,[]);
  async function cancel(t){if(!window.confirm('Cancel '+t.reference+'? '+(t.status==='CONFIRMED'?'The full test payment will be refunded.':'The reserved seats will be released.')))return;setBusy(t.reference);setError(null);try{const result=await request('/bookings/'+t.reference+'/cancel',{method:'POST'});setMessage(result.refundReference?'Booking cancelled. Test refund: '+result.refundReference:'Reservation released.');load()}catch(e){setError(e)}finally{setBusy('')}}
  const filtered=tickets.filter(t=>filter==='ALL'||t.status===filter);
  return <main className="wrap page"><div className="section-title"><div><h1>My trips</h1><p>Review upcoming journeys and past reservations.</p></div><Link to="/" className="button primary">Find a bus</Link></div>
    <div className="filters">{['ALL','CONFIRMED','HELD','CANCELLED','EXPIRED'].map(s=><button className={'chip '+(filter===s?'active':'')} onClick={()=>setFilter(s)} key={s}>{s==='ALL'?'All trips':s[0]+s.slice(1).toLowerCase()}</button>)}</div><Success>{message}</Success><ErrorBox error={error}/>
    {loading?<Loading/>:!filtered.length?<Empty title="No matching trips" description="Your reservations will appear here." action={<Link className="button secondary" to="/">Search buses</Link>}/>:<div className="history-list">{filtered.map(t=><article className="card history-card" key={t.reference}><div className="history-main"><div><div className="history-ref">{t.reference}</div><h3>{t.origin} → {t.destination}</h3><p>{dateLabel(t.departure)} · {time(t.departure)} · {t.operatorName}</p><p>Seats {t.seats.join(', ')} · {money(t.total)}</p>{t.refundReference&&<small className="refund-note">Refunded · {t.refundReference}</small>}</div><Status status={t.status}/></div>
      <div className="history-actions"><Link className="button secondary small" to={t.status==='HELD'?'/checkout/'+t.reference:'/ticket/'+t.reference}>{t.status==='HELD'?'Complete payment':'View details'}</Link>{['CONFIRMED','HELD'].includes(t.status)&&new Date(t.departure)>new Date()&&<button className="button text-danger small" disabled={busy===t.reference} onClick={()=>cancel(t)}>{busy===t.reference?'Cancelling…':'Cancel reservation'}</button>}</div></article>)}</div>}
  </main>;
}
export function NotificationsPage(){
  const [list,setList]=useState([]),[error,setError]=useState(null),[busy,setBusy]=useState(true);
  function load(){setBusy(true);request('/notifications/me').then(setList).catch(setError).finally(()=>setBusy(false))}
  useEffect(()=>{load()},[]);
  async function read(n){try{await request('/notifications/'+n.eventId+'/read',{method:'PUT'});setList(list.map(x=>x.eventId===n.eventId?{...x,readFlag:true}:x))}catch(e){setError(e)}}
  return <main className="wrap page narrow"><div className="section-title"><div><h1>Notifications</h1><p>Booking and refund updates, delivered to your account.</p></div><button className="button secondary small" onClick={load}>Refresh</button></div><ErrorBox error={error}/>{busy?<Loading/>:!list.length?<Empty title="You're all caught up" description="Booking confirmations and cancellations will appear here."/>:<div className="notifications">{list.map(n=><article className={'card notification '+(!n.readFlag?'unread':'')} key={n.eventId}><div className="notification-dot"/><div><h3>{n.title}</h3><p>{n.message}</p><small>{new Date(n.createdAt).toLocaleString('en-IN',{timeZone:'Asia/Kolkata'})}</small><div className="notification-actions"><Link to={'/ticket/'+n.bookingReference}>View reservation</Link>{!n.readFlag&&<button className="text-button" onClick={()=>read(n)}>Mark as read</button>}</div></div></article>)}</div>}</main>;
}
export function ProfilePage(){
  const [profile,setProfile]=useState(null),[error,setError]=useState(null),[message,setMessage]=useState(''),[busy,setBusy]=useState(false);
  useEffect(()=>{request('/passengers/me').then(setProfile).catch(setError)},[]);
  async function submit(e){e.preventDefault();setBusy(true);setError(null);setMessage('');try{setProfile(await request('/passengers/me',{method:'PUT',body:{name:profile.name,phone:profile.phone}}));setMessage('Profile updated successfully.')}catch(e){setError(e)}finally{setBusy(false)}}
  return <main className="wrap page narrow"><h1>Your profile</h1><p className="muted">Keep your passenger details up to date.</p><ErrorBox error={error}/>{!profile?!error&&<Loading/>:<section className="card profile"><form onSubmit={submit}><Field label="Full name"><input required value={profile.name} onChange={e=>setProfile({...profile,name:e.target.value})}/></Field><Field label="Email address"><input disabled value={profile.email}/></Field><Field label="Mobile number"><input required pattern="[+0-9][0-9]{9,14}" value={profile.phone} onChange={e=>setProfile({...profile,phone:e.target.value})}/></Field><Success>{message}</Success><button className="button primary" disabled={busy}>{busy?'Saving…':'Save changes'}</button></form></section>}</main>;
}
