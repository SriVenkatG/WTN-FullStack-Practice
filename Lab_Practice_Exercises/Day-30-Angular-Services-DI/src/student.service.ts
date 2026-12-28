import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Student,sampleStudents} from './student';
@Injectable({providedIn:'root'})
export class StudentService {
 private students=sampleStudents.map(s=>({...s}));
 getStudents(){return this.students.map(s=>({...s}))}
 getStudentById(id:number){return this.students.find(s=>s.studentId===id)}
 addStudent(student:Student){if(this.getStudentById(student.studentId))throw new Error('Duplicate ID');this.students.push({...student})}
 updateStudent(id:number,student:Student){const i=this.students.findIndex(s=>s.studentId===id);if(i<0)throw new Error('Not found');this.students[i]={...student,studentId:id}}
 deleteStudent(id:number){this.students=this.students.filter(s=>s.studentId!==id)}
}
@Injectable({providedIn:'root'})
export class StudentApiService {
 private readonly url='/backend/students';
 constructor(private http:HttpClient){}
 getStudents(){return this.http.get<Student[]>(this.url)}
 getStudentById(id:number){return this.http.get<Student>(this.url+'/'+id)}
 addStudent(student:Student){return this.http.post<Student>(this.url,student)}
 updateStudent(id:number,student:Student){return this.http.put<Student>(this.url+'/'+id,student)}
 deleteStudent(id:number){return this.http.delete<void>(this.url+'/'+id)}
}
