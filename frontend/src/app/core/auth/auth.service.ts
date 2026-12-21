import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { API_BASE_URL } from '../api.config';
import { AuthResponse, UsuarioResponse } from '../../shared/models/api.models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  readonly usuario = signal<UsuarioResponse | null>(null);
  readonly autenticado = signal(this.possuiToken());

  login(email: string, senha: string) {
    return this.http.post<AuthResponse>(`${API_BASE_URL}/auth/login`, { email, senha });
  }

  registrar(nome: string, email: string, senha: string) {
    return this.http.post<AuthResponse>(`${API_BASE_URL}/auth/register`, { nome, email, senha });
  }

  salvarSessao(resposta: AuthResponse): void {
    localStorage.setItem('access_token', resposta.token);
    this.usuario.set(resposta.usuario);
    this.autenticado.set(true);
  }

  sair(): void {
    localStorage.removeItem('access_token');
    this.usuario.set(null);
    this.autenticado.set(false);
    void this.router.navigate(['/login']);
  }

  token(): string | null {
    return localStorage.getItem('access_token');
  }

  private possuiToken(): boolean {
    return !!localStorage.getItem('access_token');
  }
}
