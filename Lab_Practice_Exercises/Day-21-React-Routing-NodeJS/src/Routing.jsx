import {Link,Outlet,useParams,useNavigate} from 'react-router-dom';
import {students,courses} from './data';
export function StudentRoutes(){return <section><h2>Students</h2>{students.map(s=><p key={s.studentId}><Link to={String(s.studentId)}>{s.studentName}</Link></p>)}<Outlet/></section>}
export function StudentProfile(){const {id}=useParams(),navigate=useNavigate(),student=students.find(s=>String(s.studentId)===id);return <article>{student?<><h3>{student.studentName}</h3><p>{student.department} – {student.marks}</p></>:<p>Student not found</p>}<button onClick={()=>navigate('/students')}>Back</button></article>}
export function Courses(){return <section><h2>Courses</h2><ul>{courses.map(c=><li key={c}>{c}</li>)}</ul></section>}
export function About(){return <section><h2>About</h2><p>Student management React practice project.</p></section>}
