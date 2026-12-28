import {NavLink,Routes,Route} from 'react-router-dom';
import Welcome from './Welcome';
import Components,{Header,Footer} from './Components';
import StatePractice from './StatePractice';
import Lifecycle from './Lifecycle';
import Forms from './Forms';
import Reuse from './Reuse';
import {AuthProvider,Protected,Login} from './Auth';
import {StudentRoutes,StudentProfile,Courses,About} from './Routing';
import ApiStudents from './ApiStudents';
export default function App(){
 const menu=[['/','Home'],['/components','Components'],['/state','Props & state'],['/lifecycle','Lifecycle'],['/forms','Forms'],['/reuse','Reuse'],['/students','Students'],['/courses','Courses'],['/about','About'],['/login','Login'],['/dashboard','Dashboard'],['/api','API integration']];
 return <AuthProvider><Header/><nav>{menu.map(([path,label])=><NavLink key={path} to={path} end={path==='/'}>{label}</NavLink>)}</nav><main><Routes>
 <Route path="/" element={<Welcome/>}/><Route path="/components" element={<Components/>}/><Route path="/state" element={<StatePractice/>}/><Route path="/lifecycle" element={<Lifecycle/>}/><Route path="/forms" element={<Forms/>}/><Route path="/reuse" element={<Reuse/>}/><Route path="/students" element={<StudentRoutes/>}><Route path=":id" element={<StudentProfile/>}/></Route><Route path="/courses" element={<Courses/>}/><Route path="/about" element={<About/>}/><Route path="/login" element={<Login/>}/><Route element={<Protected/>}><Route path="/dashboard" element={<ApiStudents/>}/></Route><Route path="/api" element={<ApiStudents/>}/><Route path="*" element={<p>Page not found</p>}/>
 </Routes></main><Footer/></AuthProvider>
}
