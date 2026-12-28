import React,{useEffect,useRef,useState} from 'react';
class ClassLifecycle extends React.Component {
 componentDidMount(){console.log('Class mounted')}
 componentDidUpdate(){console.log('Class updated')}
 componentWillUnmount(){console.log('Class unmounted')}
 render(){return <p>Class component: {this.props.value}</p>}
}
function EffectLifecycle({value}){
 useEffect(()=>{console.log('Function mounted');return()=>console.log('Function unmounted')},[]);
 useEffect(()=>console.log('Value changed:',value),[value]);
 return <p>Function component: {value}</p>
}
export default function Lifecycle(){
 const input=useRef(null), box=useRef(null);
 const [value,setValue]=useState(''),[submitted,setSubmitted]=useState(''),[show,setShow]=useState(true);
 return <section><h2>Events, refs and lifecycle</h2>
 <form onSubmit={e=>{e.preventDefault();setSubmitted(input.current.value);box.current.style.background='#e8f6ea'}}>
 <label>Name <input ref={input} value={value} onChange={e=>setValue(e.target.value)}/></label>
 <button type="button" onClick={()=>input.current.focus()}>Focus input</button><button>Submit</button></form>
 <p ref={box}>Submitted: {submitted}</p>
 <button onClick={()=>setShow(s=>!s)}>Mount / unmount</button>{show&&<><ClassLifecycle value={value}/><EffectLifecycle value={value}/></>}
 </section>
}
