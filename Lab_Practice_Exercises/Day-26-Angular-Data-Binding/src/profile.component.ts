import {Component} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {StudentService} from './student.service';
@Component({standalone:true,selector:'app-profile',imports:[FormsModule],template:`
<section><h2>Student profile</h2><p>Interpolation: {{student.studentName}}</p>
<label>Change name <input [(ngModel)]="student.studentName"></label>
<label>Department <input [value]="student.department" (input)="changeDept($event)"></label>
<button [disabled]="!student.studentName.trim()" (click)="save()">Save</button><p>{{message}}</p>
<p>ID: {{student.studentId}} | {{student.department}} | Marks: {{student.marks}}</p></section>`})
export class ProfileComponent {
 student; message='';
 constructor(private service:StudentService){this.student={...service.getStudents()[0]}}
 changeDept(event:Event){this.student.department=(event.target as HTMLInputElement).value}
 save(){this.service.updateStudent(this.student.studentId,this.student);this.message='Profile updated locally'}
}
