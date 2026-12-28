import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {StudentService} from './student.service';
@Component({standalone:true,imports:[CommonModule,FormsModule],template:`
<section><h2>Directives and pipes</h2><label>Department <select [(ngModel)]="department"><option value="">All</option><option>CSE</option><option>ECE</option></select></label>
@if(filtered.length===0){<p>No matching students</p>}
@for(s of filtered;track s.studentId){<p [ngClass]="s.marks>=75?'success':'error'" [ngStyle]="{'font-weight':s.marks>=75?'bold':'normal'}">{{s.studentName | uppercase}} – {{s.department | lowercase}} – {{s.marks | number:'1.2-2'}}</p>}
@switch(department){@case('CSE'){<p>Computer Science</p>}@case('ECE'){<p>Electronics</p>}@default{<p>All departments</p>}}
<p>Today: {{today | date:'mediumDate'}} | Example fee: {{1000 | currency:'INR'}}</p>
<h3>Traditional directives</h3><ul *ngIf="filtered.length"><li *ngFor="let s of filtered">{{s.studentName}}</li></ul>
<div [ngSwitch]="department"><span *ngSwitchCase="'CSE'">CSE selected</span><span *ngSwitchDefault>Other or all</span></div></section>`})
export class DirectivesComponent {
 department='';today=new Date();
 constructor(private service:StudentService){}
 get filtered(){return this.service.getStudents().filter(s=>!this.department||s.department===this.department)}
}
