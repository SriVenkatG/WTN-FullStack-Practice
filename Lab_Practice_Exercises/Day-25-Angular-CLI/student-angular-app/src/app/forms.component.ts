import {Component} from '@angular/core';
import {FormsModule,ReactiveFormsModule,FormBuilder,Validators} from '@angular/forms';
import {CommonModule} from '@angular/common';
import {StudentApiService} from './student.service';
import {Student} from './student';
@Component({standalone:true,imports:[CommonModule,FormsModule,ReactiveFormsModule],template:`
<section><h2>Template-driven form</h2><form #tf="ngForm" (ngSubmit)="submit(model)">
<label>ID <input type="number" name="studentId" [(ngModel)]="model.studentId" required min="1"></label>
<label>Name <input name="studentName" [(ngModel)]="model.studentName" required minlength="2" #name="ngModel"></label><small class="error" *ngIf="name.invalid&&name.touched">At least 2 characters are required.</small>
<label>Email <input type="email" name="email" [(ngModel)]="model.email" required email #email="ngModel"></label><small class="error" *ngIf="email.invalid&&email.touched">Valid email required.</small>
<label>Department <input name="department" [(ngModel)]="model.department" required pattern="[A-Za-z]{2,10}" #dept="ngModel"></label><small class="error" *ngIf="dept.invalid&&dept.touched">2–10 letters required.</small>
<label>Marks <input type="number" name="marks" [(ngModel)]="model.marks" required min="0" max="100" #marks="ngModel"></label><small class="error" *ngIf="marks.invalid&&marks.touched">Marks must be 0–100.</small>
<button [disabled]="tf.invalid||loading">Submit template form</button></form></section>
<section><h2>Reactive form</h2><form [formGroup]="reactive" (ngSubmit)="submit(reactive.getRawValue())">
<label *ngFor="let field of fields">{{field}} <input [type]="field==='marks'||field==='studentId'?'number':field==='email'?'email':'text'" [formControlName]="field"><small class="error" *ngIf="reactive.controls[field].invalid&&reactive.controls[field].touched">Check {{field}} (required, valid range/format).</small></label>
<button [disabled]="reactive.invalid||loading">Submit reactive form</button></form><p *ngIf="loading">Submitting...</p><p>{{message}}</p></section>`})
export class FormsComponent{
 fields: Array<keyof Student>=['studentId','studentName','department','email','marks'];
 model:Student={studentId:4,studentName:'',department:'',email:'',marks:0};
 reactive;
 loading=false;message='';
 constructor(fb:FormBuilder,private api:StudentApiService){
 this.reactive=fb.nonNullable.group({studentId:[5,[Validators.required,Validators.min(1)]],studentName:['',[Validators.required,Validators.minLength(2)]],department:['',[Validators.required,Validators.pattern('[A-Za-z]{2,10}')]],email:['',[Validators.required,Validators.email]],marks:[0,[Validators.required,Validators.min(0),Validators.max(100)]]});
 }
 submit(student:Student){this.loading=true;this.api.addStudent(student).subscribe({next:s=>{this.message='Saved '+s.studentName;this.loading=false},error:e=>{this.message='Request failed: '+e.status;this.loading=false}})}
}
