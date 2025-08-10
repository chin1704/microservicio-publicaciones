import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable, throwError, BehaviorSubject } from 'rxjs';
import { catchError, filter, take, switchMap } from 'rxjs/operators';
import { AuthService } from '../services/auth.service';

let isRefreshing = false;
let refreshTokenSubject = new BehaviorSubject<any>(null);

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);

  console.log('🔍 Interceptor ejecutándose para URL:', req.url);

  if (isAuthRequest(req)) {
    console.log('📝 Es request de auth, saltando interceptor');
    return next(req);
  }

  const token = authService.getToken();
  console.log('🔑 Token obtenido:', token ? 'Token presente' : 'Sin token');
  
  if (token) {
    req = addTokenHeader(req, token);
    console.log('✅ Header Authorization añadido');
  }

  return next(req).pipe(
    catchError(error => {
      if (error instanceof HttpErrorResponse && !isAuthRequest(req) && error.status === 401) {
        return handle401Error(req, next, authService);
      }
      return throwError(() => error);
    })
  );
};

function addTokenHeader(request: any, token: string) {
  const clonedRequest = request.clone({
    headers: request.headers.set('Authorization', `Bearer ${token}`)
  });
  
  console.log('📤 Headers enviados:', clonedRequest.headers.get('Authorization'));
  return clonedRequest;
}

function isAuthRequest(req: any): boolean {
  return req.url.includes('/auth/login') || 
         req.url.includes('/auth/register') || 
         req.url.includes('/auth/refresh');
}

function handle401Error(request: any, next: any, authService: AuthService): Observable<any> {
  if (!isRefreshing) {
    isRefreshing = true;
    refreshTokenSubject.next(null);

    const refreshToken = authService.getRefreshToken();
    if (refreshToken) {
      return authService.refreshToken().pipe(
        switchMap((token: any) => {
          isRefreshing = false;
          refreshTokenSubject.next(token.accessToken);
          return next(addTokenHeader(request, token.accessToken));
        }),
        catchError((err) => {
          isRefreshing = false;
          authService.logout();
          return throwError(() => err);
        })
      );
    }
  }

  return refreshTokenSubject.pipe(
    filter(token => token !== null),
    take(1),
    switchMap((token) => next(addTokenHeader(request, token)))
  );
}