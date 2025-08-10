import { Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { LoginComponent } from './components/auth/login/login.component.ts/login.component';
import { RegisterComponent } from './components/auth/register/register/register.component';
import { DashboardComponent } from './components/dashboard/dashboard/dashboard.component';
import { AutorListComponent } from './components/autor/autor-list/autor-list/autor-list.component';
import { PublicacionListComponent } from './components/publicaciones/publicacion-list/publicacion-list.component';
import { CrearArticuloComponent } from './components/publicaciones/crear-articulo/crear-articulo.component';
import { CrearLibroComponent } from './components/publicaciones/crear-libro/crear-libro.component';
import { RevisionComponent } from './components/publicaciones/revision/revision.component';
import { PublicacionDetailComponent } from './components/publicaciones/publicacion-detail/publicacion-detail.component';


export const routes: Routes = [
    { path: '', redirectTo: '/login', pathMatch: 'full' },
    { path: 'login', component: LoginComponent },
    { path: 'register', component: RegisterComponent },
    {
        path: 'dashboard',
        component: DashboardComponent,
        canActivate: [AuthGuard]
    },
    {
        path: 'autores',
        component: AutorListComponent,
        canActivate: [AuthGuard]
    },
    {
        path: 'publicacio_detalle/:id',
        component: PublicacionDetailComponent,
        canActivate: [AuthGuard]
    },
    {
        path: 'publicaciones',
        component: PublicacionListComponent,
        canActivate: [AuthGuard]
    },
    
    {
        path: 'publicaciones/crear-articulo',
        component: CrearArticuloComponent,
        canActivate: [AuthGuard]
    },
    {
        path: 'publicaciones/crear-libro',
        component: CrearLibroComponent,
        canActivate: [AuthGuard]
    },
    {
        path: 'publicaciones/:id/revisiones',
        component: RevisionComponent,
        canActivate: [AuthGuard]
    },
    { path: '**', redirectTo: '/login' }
];