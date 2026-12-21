import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';
import { ToastHostComponent } from './core/feedback/toast-host.component';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ToastHostComponent],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly auth = inject(AuthService);
  readonly autenticado = this.auth.autenticado;
  readonly usuario = this.auth.usuario;

  sair(): void {
    this.auth.sair();
  }
}
