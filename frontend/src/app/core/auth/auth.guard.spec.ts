import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, Router, RouterStateSnapshot, ActivatedRouteSnapshot } from '@angular/router';
import { authGuard } from './auth.guard';
import { visitanteGuard } from './visitante.guard';
import { AuthService } from './auth.service';

describe('guards', () => {
  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient()]
    }).compileComponents();
  });

  it('bloqueia rota protegida sem token', () => {
    const resultado = TestBed.runInInjectionContext(() =>
      authGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot)
    );
    expect(resultado).not.toBe(true);
  });

  it('envia visitante autenticado ao dashboard', () => {
    const auth = TestBed.inject(AuthService);
    auth.autenticado.set(true);
    const resultado = TestBed.runInInjectionContext(() =>
      visitanteGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot)
    );
    expect(resultado).not.toBe(true);
  });
});
