import {Component} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {CommonModule} from '@angular/common';
import {StudentService} from './student.service';
import {Student} from './student';
@Component({standalone:true,imports:[FormsModule,CommonModule],template:`<section><h2>Dependency injection practice</h2><ul><li *ngFor="let s of students">{{s.studentId}} {{s.studentName}} <button (click)="remove(s.studentId)">Delete</button><button (click)="select(s.studentId)">Edit</button></li></ul><label>ID <input type="number" [(ngModel)]="form.studentId"></label><label>Name <input [(ngModel)]="form.studentName"></label><button (click)="save()">Save</button><button (click)="reset()">New record</button><p>{{message}}</p></section>`})
export class LocalServiceComponent {
 students:Student[]=[];form:Student={studentId:4,studentName:'',department:'CSE',email:'sample@example.com',marks:70};edit:number|null=null;message='';
 constructor(private service:StudentService){this.refresh()}
 refresh(){this.students=this.service.getStudents()}
 select(id:number){const s=this.service.getStudentById(id);if(s){this.form={...s};this.edit=id}}
 save(){try{if(!this.form.studentName.trim())throw new Error('Name required');if(this.edit!==null)this.service.updateStudent(this.edit,this.form);else this.service.addStudent(this.form);this.refresh();this.message='Saved'}catch(e){this.message=(e as Error).message}}
 remove(id:number){this.service.deleteStudent(id);this.refresh()}
 reset(){this.edit=null;this.form={studentId:Math.max(0,...this.students.map(s=>s.studentId))+1,studentName:'',department:'CSE',email:'sample@example.com',marks:70}}
}
