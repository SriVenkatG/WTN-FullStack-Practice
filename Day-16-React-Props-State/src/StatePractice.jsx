import {useState} from 'react';
import {students} from './data';
import {StudentList} from './Components';
export default function StatePractice(){
 const [count,setCount]=useState(0);
 const [marks,setMarks]=useState(['','','']);
 const [search,setSearch]=useState('');
 const values=marks.map(Number), valid=marks.every((m,i)=>m!==''&&values[i]>=0&&values[i]<=100);
 const total=values.reduce((a,b)=>a+b,0);
 return <>
 <section><h2>Counter</h2><p>Count: {count}</p><button onClick={()=>setCount(c=>c+1)}>+</button><button onClick={()=>setCount(c=>c-1)}>-</button><button onClick={()=>setCount(0)}>Reset</button></section>
 <section><h2>Marks calculator</h2>{marks.map((mark,i)=><label key={i}>Subject {i+1} <input type="number" min="0" max="100" value={mark} onChange={e=>setMarks(old=>old.map((m,j)=>j===i?e.target.value:m))}/></label>)}
 {valid?<p>Total: {total} / 300 | Average: {(total/3).toFixed(2)} | {values.every(x=>x>=35)?'Pass':'Fail'}</p>:<p>Enter all marks between 0 and 100.</p>}</section>
 <section><h2>Student search</h2><input placeholder="Search name or department" value={search} onChange={e=>setSearch(e.target.value)}/><StudentList records={students.filter(s=>(s.studentName+' '+s.department).toLowerCase().includes(search.toLowerCase()))}/></section>
 </>;
}
