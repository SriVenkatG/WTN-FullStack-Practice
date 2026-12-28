import {students} from './data';
export default function Welcome(){
 const student=students[0];
 return <section><h2>Welcome</h2><p>{student.studentName} | {student.studentId} | {student.department}</p><p>Practice React and Spring Boot using the student records.</p></section>;
}
