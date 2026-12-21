import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting()
      ]
    });
  });

  it('anexa Bearer apenas em /api protegido', () => {
    const http = TestBed.inject(HttpClient);
    const testing = TestBed.inject(HttpTestingController);
    localStorage.setItem('access_token', 'token-teste');

    http.get('/api/auth/me').subscribe();
    const request = testing.expectOne('/api/auth/me');
    expect(request.request.headers.get('Authorization')).toBe('Bearer token-teste');
    request.flush({});

    http.post('/api/auth/login', {}).subscribe();
    const login = testing.expectOne('/api/auth/login');
    expect(login.request.headers.has('Authorization')).toBe(false);
    login.flush({});
  });
});
