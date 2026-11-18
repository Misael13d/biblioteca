import { Routes } from '@angular/router';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { AuthLayoutComponent } from './layout/auth-layout/auth-layout.component';
import { LoginComponent } from './features/auth/login/login.component';
import { PersonalListComponent } from './features/personal/personal-list/personal-list.component';
import { authGuard } from './core/guards/auth.guards';
import { NotFoundComponent } from './features/not-found/not-found.component';
import { WelcomeComponent } from './features/welcome/welcome.component';
import { AreasListComponent } from './features/areas/areas-list/areas-list.component';
import { EditorialesListComponent } from './features/editoriales/editoriales-list/editoriales-list.component';
import { TiposListComponent } from './features/tipos/tipos-list/tipos-list.component';
import { AutoresListComponent } from './features/autores/autores-list/autores-list.component';
import { RolesListComponent } from './features/roles/roles-list/roles-list.component';
import { MenusListComponent } from './features/menus/menus-list/menus-list.component';
import { TextosListComponent } from './features/textos/textos-list/textos-list.component';
import { EjemplaresListComponent } from './features/ejemplares/ejemplares-list/ejemplares-list.component';
import { PrestamosListComponent } from './features/prestamos/prestamos-list/prestamos-list.component';

export const routes: Routes = [
  {
    path: '',
    component: MainLayoutComponent,
    children: [
      { path: '', component: WelcomeComponent },
      { path: 'personal', component: PersonalListComponent, canActivate: [authGuard] },
      { path: 'areas', component: AreasListComponent, canActivate: [authGuard] },
      { path: 'editoriales', component: EditorialesListComponent, canActivate: [authGuard] },
      { path: 'tipos', component: TiposListComponent, canActivate: [authGuard]},
      { path: 'autores', component: AutoresListComponent, canActivate: [authGuard]},
      { path: 'roles', component: RolesListComponent, canActivate: [authGuard] },
      { path: 'menus', component: MenusListComponent, canActivate: [authGuard] },
      { path: 'textos', component: TextosListComponent, canActivate: [authGuard]},
      { path: 'ejemplares', component: EjemplaresListComponent, canActivate: [authGuard] },
      { path: 'prestamos', component: PrestamosListComponent, canActivate: [authGuard] }
      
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