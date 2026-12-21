import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.page.html',
  styleUrl: './login.page.css'
})
export class LoginPage {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly enviando = signal(false);
  readonly erro = signal('');
  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    senha: ['', Validators.required]
  });

  enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.erro.set('');
    this.auth.login(this.form.controls.email.value, this.form.controls.senha.value).subscribe({
      next: resposta => {
        this.auth.salvarSessao(resposta);
        void this.router.navigate(['/dashboard']);
      },
      error: (erro: HttpErrorResponse) => {
        this.erro.set(erro.status === 401 ? 'E-mail ou senha inválidos.' : 'Não foi possível entrar.');
        this.enviando.set(false);
      }
    });
  }
}
