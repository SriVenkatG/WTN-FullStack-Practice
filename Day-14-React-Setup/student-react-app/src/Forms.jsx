import {useRef,useState} from 'react';
const initial={studentName:'',rollNumber:'',email:'',department:'',gender:''};
function validate(s){
 const errors={};Object.keys(initial).forEach(k=>{if(!String(s[k]||'').trim())errors[k]='Required'});
 if(s.email&&!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(s.email))errors.email='Enter a valid email';
 if(s.rollNumber&&!/^[A-Za-z0-9]{5,20}$/.test(s.rollNumber))errors.rollNumber='Use 5–20 letters/numbers';
 return errors;
}
export function RegistrationForm({onRegister}){
 const [form,setForm]=useState(initial),[errors,setErrors]=useState({});
 const update=e=>setForm({...form,[e.target.name]:e.target.value});
 return <form onSubmit={e=>{e.preventDefault();const issues=validate(form);setErrors(issues);if(!Object.keys(issues).length)onRegister({...form})}} noValidate>
 {Object.keys(initial).map(key=><label key={key}>{key}<br/>{key==='gender'?<select name={key} value={form[key]} onChange={update}><option value="">Select</option><option>Female</option><option>Male</option><option>Other</option></select>:<input name={key} value={form[key]} onChange={update}/>} <span className="error">{errors[key]}</span></label>)}
 <button>Register</button></form>;
}
export default function Forms(){
 const [record,setRecord]=useState(null),[uncontrolled,setUncontrolled]=useState('');
 const input=useRef(null);
 return <section><h2>Student registration</h2><RegistrationForm onRegister={setRecord}/>{record&&<pre>{JSON.stringify(record,null,2)}</pre>}
 <h3>Uncontrolled input</h3><form onSubmit={e=>{e.preventDefault();setUncontrolled(input.current.value)}}><input ref={input} defaultValue="CSE"/><button>Read value</button></form><p>{uncontrolled}</p></section>
}
