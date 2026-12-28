import {Component,AfterViewInit,OnInit,ViewChild,Inject} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ActivatedRoute,RouterLink} from '@angular/router';
import {MatTableDataSource,MatTableModule} from '@angular/material/table';
import {MatPaginator,MatPaginatorModule} from '@angular/material/paginator';
import {MatSort,MatSortModule} from '@angular/material/sort';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';
import {MAT_DIALOG_DATA,MatDialog,MatDialogModule,MatDialogRef} from '@angular/material/dialog';
import {Student} from './student';
import {StudentApiService} from './student.service';
@Component({standalone:true,imports:[CommonModule,FormsModule,MatDialogModule,MatFormFieldModule,MatInputModule,MatButtonModule],template:`
<h2 mat-dialog-title>{{data.edit?'Edit':'Add'}} student</h2><mat-dialog-content><form #form="ngForm" (ngSubmit)="dialog.close(student)">
<mat-form-field *ngFor="let field of fields"><mat-label>{{field}}</mat-label><input matInput [name]="field" [type]="field==='studentId'||field==='marks'?'number':field==='email'?'email':'text'" [min]="field==='studentId'?1:field==='marks'?0:null" [max]="field==='marks'?100:null" [readonly]="data.edit&&field==='studentId'" [(ngModel)]="student[field]" required></mat-form-field><button mat-raised-button color="primary" [disabled]="form.invalid">Save</button>
</form></mat-dialog-content><mat-dialog-actions><button mat-button (click)="dialog.close()">Cancel</button></mat-dialog-actions>`})
export class EditDialog{
 fields:Array<keyof Student>=['studentId','studentName','department','email','marks'];
 student:Student;
 constructor(public dialog:MatDialogRef<EditDialog>,@Inject(MAT_DIALOG_DATA) public data:{student:Student,edit:boolean}){this.student={...data.student}}
}
@Component({standalone:true,imports:[CommonModule,RouterLink,MatTableModule,MatPaginatorModule,MatSortModule,MatFormFieldModule,MatInputModule,MatButtonModule,MatDialogModule],template:`
<section><h2>Student dashboard</h2><button mat-raised-button color="primary" (click)="open()">Add student</button><button mat-button (click)="load()">Refresh</button>
<mat-form-field><mat-label>Search</mat-label><input matInput (input)="search($event)"></mat-form-field>
<p *ngIf="loading">Loading students...</p><p class="error" *ngIf="error">{{error}}</p>
<div class="table-wrap"><table mat-table [dataSource]="data" matSort>
<ng-container *ngFor="let column of fields" [matColumnDef]="column"><th mat-header-cell *matHeaderCellDef mat-sort-header>{{column}}</th><td mat-cell *matCellDef="let s">{{s[column]}}</td></ng-container>
<ng-container matColumnDef="actions"><th mat-header-cell *matHeaderCellDef>Actions</th><td mat-cell *matCellDef="let s"><a [routerLink]="['/students',s.studentId]">Details</a><button mat-button (click)="open(s)">Edit</button><button mat-button color="warn" (click)="remove(s.studentId)">Delete</button></td></ng-container>
<tr mat-header-row *matHeaderRowDef="columns"></tr><tr mat-row *matRowDef="let row;columns:columns"></tr></table></div>
<mat-paginator [pageSize]="5" [pageSizeOptions]="[5,10,20]"></mat-paginator><p *ngIf="!loading&&!data.data.length">No records returned.</p></section>`})
export class DashboardComponent implements OnInit,AfterViewInit{
 fields=['studentId','studentName','department','email','marks'];columns=[...this.fields,'actions'];data=new MatTableDataSource<Student>();
 loading=false;error='';
 @ViewChild(MatPaginator) paginator!:MatPaginator;@ViewChild(MatSort) sort!:MatSort;
 constructor(private api:StudentApiService,private dialog:MatDialog){}
 ngOnInit(){this.load()}
 ngAfterViewInit(){this.data.paginator=this.paginator;this.data.sort=this.sort}
 load(){this.loading=true;this.error='';this.api.getStudents().subscribe({next:list=>{this.data.data=list;this.loading=false},error:e=>{this.error='API unavailable ('+e.status+'). Start Spring Boot.';this.loading=false}})}
 search(e:Event){this.data.filter=(e.target as HTMLInputElement).value.trim().toLowerCase();this.paginator.firstPage()}
 open(student?:Student){const data={student:student||{studentId:1,studentName:'',department:'',email:'',marks:0},edit:!!student};
 this.dialog.open(EditDialog,{data,width:'560px'}).afterClosed().subscribe((value:Student|undefined)=>{if(value){const call=student?this.api.updateStudent(student.studentId,value):this.api.addStudent(value);call.subscribe({next:()=>this.load(),error:e=>this.error='Save failed ('+e.status+')'})}})}
 remove(id:number){if(confirm('Delete student '+id+'?'))this.api.deleteStudent(id).subscribe({next:()=>this.load(),error:e=>this.error='Delete failed ('+e.status+')'})}
}
@Component({standalone:true,imports:[CommonModule,RouterLink],template:`<section><h2>Student details</h2><p *ngIf="loading">Loading...</p><p class="error">{{error}}</p><article *ngIf="student"><p>{{student.studentName}} ({{student.studentId}})</p><p>{{student.department}} | {{student.email}} | {{student.marks}}</p></article><a routerLink="/students">Back</a></section>`})
export class StudentDetailsComponent implements OnInit{
 student?:Student;loading=true;error='';
 constructor(private route:ActivatedRoute,private api:StudentApiService){}
 ngOnInit(){this.route.paramMap.subscribe(params=>{this.loading=true;this.error='';this.student=undefined;this.api.getStudentById(Number(params.get('id'))).subscribe({next:s=>{this.student=s;this.loading=false},error:e=>{this.error='Student unavailable ('+e.status+')';this.loading=false}})})}
}
