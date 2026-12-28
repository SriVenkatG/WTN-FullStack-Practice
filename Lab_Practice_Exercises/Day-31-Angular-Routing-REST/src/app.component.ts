import {Component} from '@angular/core';
import {RouterLink,RouterLinkActive,RouterOutlet} from '@angular/router';
import {CommonModule} from '@angular/common';
import {MatToolbarModule} from '@angular/material/toolbar';
import {MatSidenavModule} from '@angular/material/sidenav';
import {MatButtonModule} from '@angular/material/button';
import {HeaderComponent,FooterComponent} from './home.component';
@Component({selector:'app-root',standalone:true,imports:[CommonModule,RouterLink,RouterLinkActive,RouterOutlet,MatToolbarModule,MatSidenavModule,MatButtonModule,HeaderComponent,FooterComponent],template:`
<mat-toolbar color="primary"><button mat-button (click)="side.toggle()">Menu</button><app-header/></mat-toolbar>
<mat-sidenav-container><mat-sidenav #side mode="side" opened><nav><a *ngFor="let link of links" [routerLink]="link.path" routerLinkActive="active" [routerLinkActiveOptions]="{exact:true}">{{link.name}}</a></nav></mat-sidenav>
<mat-sidenav-content><main><router-outlet/></main><app-footer/></mat-sidenav-content></mat-sidenav-container>`})
export class AppComponent{links=[{path:'/home',name:'Home'},{path:'/profile',name:'Data binding'},{path:'/directives',name:'Directives and pipes'},{path:'/communication',name:'Communication & lifecycle'},{path:'/service',name:'Services & DI'},{path:'/add-student',name:'Forms'},{path:'/students',name:'Dashboard'}]}
