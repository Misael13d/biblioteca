import { Routes } from '@angular/router';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { AuthLayoutComponent } from './layout/auth-layout/auth-layout.component';
import { LoginComponent } from './features/auth/login/login.component';
import { PersonalListComponent } from './features/personal/personal-list/personal-list.component';
import { authGuard } from './core/guards/auth.guards';
import { NotFoundComponent } from './features/not-found/not-found.component';
import { WelcomeComponent } from './features/welcome/welcome.component';

export const routes: Routes = [
  {
    path: '',
    component: MainLayoutComponent,
    children: [
      { path: '', component: WelcomeComponent },
      { path: 'personal', component: PersonalListComponent, canActivate: [authGuard] }
      
      //roles menus clientes
    ]
  },
  {
    path: 'login',
    component: AuthLayoutComponent,
    children: [
      { path: '', component: LoginComponent }
    ]
  },
  { path: '**', component: NotFoundComponent }
];