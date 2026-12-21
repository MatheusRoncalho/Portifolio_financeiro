import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './registro.page.html',
  styleUrl: './registro.page.css'
})
export class RegistroPage {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly enviando = signal(false);
  readonly erro = signal('');
  readonly form = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]]
  });

  enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.erro.set('');
    this.auth.registrar(this.form.controls.nome.value, this.form.controls.email.value, this.form.controls.senha.value).subscribe({
      next: resposta => {
        this.auth.salvarSessao(resposta);
        void this.router.navigate(['/dashboard']);
      },
      error: (erro: HttpErrorResponse) => {
        this.erro.set(erro.status === 409 ? 'E-mail já cadastrado.' : 'Não foi possível registrar.');
        this.enviando.set(false);
      }
    });
  }
}
