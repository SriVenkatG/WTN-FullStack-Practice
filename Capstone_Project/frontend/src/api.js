let session = null;
export function setApiSession(value){session=value;}
export async function request(path,options={}){
  const {body, ...rest}=options;
  const headers={Accept:'application/json',...rest.headers};
  if(body!==undefined) headers['Content-Type']='application/json';
  if(session?.token)headers.Authorization='Bearer '+session.token;
  let response;
  try{response=await fetch('/api'+path,{...rest,headers,...(body!==undefined?{body:JSON.stringify(body)}:{})});}
  catch{throw new Error('Unable to connect. Check your connection and try again.');}
  if(!response.ok){
    let detail={};try{detail=await response.json();}catch{}
    const error=new Error(detail.message||'Request failed ('+response.status+').');
    error.status=response.status;error.fields=detail.fields||{};
    if(response.status===401&&session){window.dispatchEvent(new Event('wayline-session-expired'));}
    throw error;
  }
  if(response.status===204)return null;
  if(response.headers.get('content-type')?.includes('application/pdf'))return response.blob();
  return response.json();
}
export const money=value=>new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR',maximumFractionDigits:0}).format(value||0);
export const time=value=>value?new Date(value).toLocaleTimeString('en-IN',{hour:'2-digit',minute:'2-digit',hour12:true}):'–';
export const dateLabel=value=>value?new Date(value).toLocaleDateString('en-IN',{day:'numeric',month:'short',year:'numeric'}):'–';
export const today=()=>new Intl.DateTimeFormat('en-CA',{timeZone:'Asia/Kolkata',year:'numeric',month:'2-digit',day:'2-digit'}).format(new Date());
export function tomorrow(){const day=new Date(today()+'T12:00:00Z');day.setUTCDate(day.getUTCDate()+1);return day.toISOString().slice(0,10);}
export const busLabel=type=>({AC_SEATER:'AC seater',NON_AC_SEATER:'Non-AC seater',AC_SLEEPER:'AC sleeper'}[type]||type);
export function duration(a,b){const min=Math.round((new Date(b)-new Date(a))/60000);return Math.floor(min/60)+'h '+min%60+'m';}
export function download(blob,filename){const url=URL.createObjectURL(blob);const a=document.createElement('a');a.href=url;a.download=filename;a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);}
