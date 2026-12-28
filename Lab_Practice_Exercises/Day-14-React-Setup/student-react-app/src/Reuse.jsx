import {useEffect,useState} from 'react';
import {StudentList} from './Components';
import {courses} from './data';
export function withLogger(Component){
 return function Logged(props){useEffect(()=>{console.log(Component.name+' mounted');return()=>console.log(Component.name+' unmounted')},[]);return <Component {...props}/>}
}
function CourseList(){return <ul>{courses.map(c=><li key={c}>{c}</li>)}</ul>}
const LoggedStudentList=withLogger(StudentList),LoggedCourseList=withLogger(CourseList);
function MouseCounter({render}){const [count,setCount]=useState(0);return <div><button onClick={()=>setCount(c=>c+1)}>Increment</button>{render(count)}</div>}
export default function Reuse(){return <section><h2>Higher order components</h2><LoggedStudentList/><LoggedCourseList/><h3>Render props</h3><MouseCounter render={count=><p>Count from render prop: {count}</p>}/></section>}
