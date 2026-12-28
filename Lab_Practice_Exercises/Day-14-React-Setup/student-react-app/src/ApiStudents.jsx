import {useEffect,useState} from 'react';
const empty={studentId:'',studentName:'',department:'',email:'',marks:''};
async function request(path='',options={}){
 const response=await fetch('/backend/students'+path,{...options,headers:{'Content-Type':'application/json',...options.headers}});
 if(!response.ok)throw new Error('Request failed ('+response.status+')');
 return response.status===204?null:response.json();
}
export default function ApiStudents(){
 const [records,setRecords]=useState([]),[form,setForm]=useState(empty),[edit,setEdit]=useState(null);
 const [search,setSearch]=useState(''),[loading,setLoading]=useState(false),[error,setError]=useState('');
 async function load(){setLoading(true);setError('');try{setRecords(await request())}catch(e){setError(e.message+' — start the Spring Boot JPA app.')}finally{setLoading(false)}}
 useEffect(()=>{load()},[]);
 async function save(e){e.preventDefault();setError('');setLoading(true);try{const data={...form,studentId:Number(form.studentId),marks:Number(form.marks)};await request(edit===null?'':'/'+edit,{method:edit===null?'POST':'PUT',body:JSON.stringify(data)});setForm(empty);setEdit(null);await load()}catch(e){setError(e.message);setLoading(false)}}
 async function remove(id){if(!window.confirm('Delete student '+id+'?'))return;setLoading(true);try{await request('/'+id,{method:'DELETE'});await load()}catch(e){setError(e.message);setLoading(false)}}
 return <section><h2>Spring Boot API integration</h2><form onSubmit={save}><div className="row">{Object.keys(empty).map(k=><label key={k}>{k}<br/><input required disabled={k==='studentId'&&edit!==null} type={k==='email'?'email':['marks','studentId'].includes(k)?'number':'text'} min={k==='marks'?0:k==='studentId'?1:undefined} max={k==='marks'?100:undefined} value={form[k]} onChange={e=>setForm({...form,[k]:e.target.value})}/></label>)}</div><button disabled={loading}>{edit===null?'Add student':'Update student'}</button><button type="button" onClick={()=>{setForm(empty);setEdit(null)}}>Clear</button></form>
 <input placeholder="Search students" value={search} onChange={e=>setSearch(e.target.value)}/><button onClick={load}>Refresh</button>
 {loading&&<p>Loading...</p>}{error&&<p className="error" role="alert">{error}</p>}
 <div className="table-wrap"><table><thead><tr><th>ID</th><th>Name</th><th>Department</th><th>Email</th><th>Marks</th><th>Actions</th></tr></thead><tbody>
 {records.filter(s=>(s.studentName+' '+s.department+' '+s.studentId).toLowerCase().includes(search.toLowerCase())).map(s=><tr key={s.studentId}><td>{s.studentId}</td><td>{s.studentName}</td><td>{s.department}</td><td>{s.email}</td><td>{s.marks}</td><td><button onClick={()=>{setEdit(s.studentId);setForm({...empty,...Object.fromEntries(Object.keys(empty).map(k=>[k,s[k]]))})}}>Edit</button><button className="danger" onClick={()=>remove(s.studentId)}>Delete</button></td></tr>)}
 </tbody></table></div>{!loading&&!records.length&&<p>No students found.</p>}</section>
}
