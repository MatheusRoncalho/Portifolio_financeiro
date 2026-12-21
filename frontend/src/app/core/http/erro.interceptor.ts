import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { ToastService } from '../feedback/toast.service';

export const erroInterceptor: HttpInterceptorFn = (request, next) => next(request).pipe(
  catchError((erro: unknown) => {
    if (erro instanceof HttpErrorResponse && erro.status === 401) {
      const auth = inject(AuthService);
      auth.sair();
      inject(Router).navigate(['/login']);
      inject(ToastService).erro('Sessão', 'Sua sessão expirou.');
    }
    return throwError(() => erro);
  })
);
