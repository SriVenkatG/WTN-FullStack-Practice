import {bootstrapApplication} from '@angular/platform-browser';
import {provideAnimations} from '@angular/platform-browser/animations';
import {provideHttpClient} from '@angular/common/http';
import {provideRouter,Routes} from '@angular/router';
import {AppComponent} from './app/app.component';
import {HomeComponent} from './app/home.component';
import {ProfileComponent} from './app/profile.component';
import {DirectivesComponent} from './app/directives.component';
import {ParentComponent} from './app/communication.component';
import {LocalServiceComponent} from './app/local-service.component';
import {FormsComponent} from './app/forms.component';
import {DashboardComponent,StudentDetailsComponent} from './app/dashboard.component';
const routes:Routes=[
 {path:'',redirectTo:'home',pathMatch:'full'},
 {path:'home',component:HomeComponent},{path:'profile',component:ProfileComponent},
 {path:'directives',component:DirectivesComponent},{path:'communication',component:ParentComponent},
 {path:'service',component:LocalServiceComponent},{path:'students',component:DashboardComponent},
 {path:'students/:id',component:StudentDetailsComponent},{path:'add-student',component:FormsComponent},
 {path:'**',redirectTo:'home'}
];
bootstrapApplication(AppComponent,{providers:[provideRouter(routes),provideHttpClient(),provideAnimations()]}).catch(console.error);
