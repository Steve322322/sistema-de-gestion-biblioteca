import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { adminGuard } from './guards/admin.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login').then(m => m.Login)
  },
  {
    path: 'home',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/home/home').then(m => m.Home)
  },
  {
    path: 'categorias',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/categorias/categorias').then(m => m.Categorias)
  },
  {
    path: 'libros',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/libros/libros').then(m => m.Libros)
  },
  {
    path: 'usuarios',
    canActivate: [adminGuard],
    loadComponent: () => import('./pages/usuarios/usuarios').then(m => m.Usuarios)
  },
  { path: '**', redirectTo: 'login' }
];