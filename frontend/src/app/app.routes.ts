import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { visitanteGuard } from './core/auth/visitante.guard';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./features/auth/login.page').then(m => m.LoginPage), canActivate: [visitanteGuard] },
  { path: 'registro', loadComponent: () => import('./features/auth/registro.page').then(m => m.RegistroPage), canActivate: [visitanteGuard] },
  { path: 'dashboard', loadComponent: () => import('./features/shared/em-construcao.component').then(m => m.EmConstrucaoComponent), canActivate: [authGuard] },
  { path: 'orcamento', loadComponent: () => import('./features/shared/em-construcao.component').then(m => m.EmConstrucaoComponent), canActivate: [authGuard] },
  { path: 'lancamentos', loadComponent: () => import('./features/shared/em-construcao.component').then(m => m.EmConstrucaoComponent), canActivate: [authGuard] },
  { path: 'carteiras', loadComponent: () => import('./features/shared/em-construcao.component').then(m => m.EmConstrucaoComponent), canActivate: [authGuard] },
  { path: 'configuracoes', loadComponent: () => import('./features/shared/em-construcao.component').then(m => m.EmConstrucaoComponent), canActivate: [authGuard] },
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: '**', redirectTo: 'dashboard' }
];
