import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith('/api/') || request.url.includes('/auth/login') || request.url.includes('/auth/register')) {
    return next(request);
  }
  const token = localStorage.getItem('access_token');
  if (!token) {
    return next(request);
  }
  return next(request.clone({
    setHeaders: { Authorization: `Bearer ${token}` }
  }));
};
