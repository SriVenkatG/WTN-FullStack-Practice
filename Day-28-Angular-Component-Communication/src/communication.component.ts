import {Component,Input,Output,EventEmitter,OnChanges,OnInit,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,OnDestroy,SimpleChanges} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Student} from './student';
import {StudentService} from './student.service';
@Component({standalone:true,selector:'student-card',template:`<article><strong>{{student.studentName}}</strong><p>{{student.department}} • {{student.marks}}</p><button (click)="selected.emit(student)">Select</button></article>`})
export class StudentCardComponent {
 @Input({required:true}) student!:Student;
 @Output() selected=new EventEmitter<Student>();
}
@Component({standalone:true,selector:'app-child',imports:[StudentCardComponent],template:`<student-card [student]="student" (selected)="selected.emit($event)"/><p>Lifecycle logs: open console.</p>`})
export class ChildComponent implements OnChanges,OnInit,DoCheck,AfterContentInit,AfterContentChecked,AfterViewInit,AfterViewChecked,OnDestroy {
 @Input({required:true}) student!:Student;
 @Output() selected=new EventEmitter<Student>();
 private firstCheck=true;private contentChecked=false;private viewChecked=false;
 ngOnChanges(changes:SimpleChanges){console.log('ngOnChanges',Object.keys(changes))}
 ngOnInit(){console.log('ngOnInit')}
 ngDoCheck(){if(this.firstCheck){console.log('ngDoCheck');this.firstCheck=false}}
 ngAfterContentInit(){console.log('ngAfterContentInit')}
 ngAfterContentChecked(){if(!this.contentChecked){console.log('ngAfterContentChecked');this.contentChecked=true}}
 ngAfterViewInit(){console.log('ngAfterViewInit')}
 ngAfterViewChecked(){if(!this.viewChecked){console.log('ngAfterViewChecked');this.viewChecked=true}}
 ngOnDestroy(){console.log('ngOnDestroy: cleanup')}
}
@Component({standalone:true,selector:'app-parent',imports:[CommonModule,StudentCardComponent,ChildComponent],template:`
<section><h2>Parent, child and lifecycle</h2><div class="cards"><student-card *ngFor="let s of students" [student]="s" (selected)="choose($event)"/></div>
<p>Selected: {{selected.studentName}}</p><button (click)="show=!show">Toggle child</button>
<app-child *ngIf="show" [student]="selected" (selected)="choose($event)"/></section>`})
export class ParentComponent implements OnInit,OnDestroy{
 students:Student[]=[];selected!:Student;show=true;private timer?:ReturnType<typeof setInterval>;
 constructor(private service:StudentService){}
 ngOnInit(){this.students=this.service.getStudents();this.selected=this.students[0];console.log('Parent loaded student records');this.timer=setInterval(()=>{},1000)}
 choose(student:Student){this.selected={...student}}
 ngOnDestroy(){if(this.timer)clearInterval(this.timer);console.log('Parent cleaned up timer')}
}
