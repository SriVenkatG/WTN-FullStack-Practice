import {Component} from '@angular/core';
import {RouterLink} from '@angular/router';
@Component({selector:'app-home',standalone:true,imports:[RouterLink],template:`<section><h2>Welcome to Student Management</h2><p>Use the navigation to practice Angular concepts.</p><a routerLink="/students">Student dashboard</a></section>`})
export class HomeComponent {}
@Component({selector:'app-footer',standalone:true,template:'<footer>WTN Angular Lab</footer>'})
export class FooterComponent {}
@Component({selector:'app-header',standalone:true,template:'<h1 style="margin:0;font-size:20px">Student Management Practice</h1>'})
export class HeaderComponent {}
