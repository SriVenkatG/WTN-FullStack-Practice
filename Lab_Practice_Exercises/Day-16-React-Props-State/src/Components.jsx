import {students} from './data';
export function Header(){return <header><h1>Student Management Practice</h1></header>}
export function Footer(){return <footer>WTN React Lab</footer>}
export function StudentCard({studentId,studentName,department,marks}){
 return <article><strong>{studentName}</strong><p>ID: {studentId}</p><p>{department} • {marks} marks</p></article>;
}
export function StudentDetails({student}){return <p>{student.studentName} – {student.email}</p>}
export function StudentList({records=students}){return <div className="cards">{records.map(s=><StudentCard key={s.studentId} {...s}/>)}</div>}
export default function Components(){return <section><h2>Student components</h2><StudentList/><StudentDetails student={students[0]}/></section>}
