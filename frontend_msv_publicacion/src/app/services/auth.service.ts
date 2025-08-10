import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, throwError } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { Router } from '@angular/router';
import { LoginRequest, RegisterRequest, AuthResponse, RefreshTokenRequest } from '../models/auth.model';
import { Autor } from '../models/autor.model';

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private readonly API_URL = 'http://localhost:8080/api/auth';
    private readonly TOKEN_KEY = 'token';
    private readonly REFRESH_TOKEN_KEY = 'refresh_token';

    private currentUserSubject = new BehaviorSubject<Autor | null>(null);
    public currentUser$ = this.currentUserSubject.asObservable();

    constructor(
        private http: HttpClient,
        private router: Router
    ) {
        this.loadCurrentUser();
    }

    login(credentials: LoginRequest): Observable<AuthResponse> {
        return this.http.post<AuthResponse>(`${this.API_URL}/login`, credentials).pipe(
            map(response => {
                this.setTokens(response.accessToken, response.refreshToken);
                this.currentUserSubject.next(response.autorInfo);
                return response;
            }),
            catchError(error => {
                console.error('Error en login:', error);
                return throwError(() => error);
            })
        );
    }

    register(userData: RegisterRequest): Observable<any> {
        return this.http.post(`${this.API_URL}/register`, userData).pipe(
            catchError(error => {
                console.error('Error en registro:', error);
                return throwError(() => error);
            })
        );
    }

    refreshToken(): Observable<any> {
        const refreshToken = this.getRefreshToken();
        if (!refreshToken) {
            return throwError(() => 'No refresh token available');
        }

        const request: RefreshTokenRequest = { refreshToken };
        return this.http.post<any>(`${this.API_URL}/refresh`, request).pipe(
            map(response => {
                this.setToken(response.accessToken);
                return response;
            }),
            catchError(error => {
                this.logout();
                return throwError(() => error);
            })
        );
    }

    getCurrentUser(): Observable<Autor> {
        return this.http.get<Autor>(`${this.API_URL}/me`);
    }

    getCurrentUserValue(): Autor | null {
        return this.currentUserSubject.value;
    }

    logout(): void {
        localStorage.removeItem(this.TOKEN_KEY);
        localStorage.removeItem(this.REFRESH_TOKEN_KEY);
        this.currentUserSubject.next(null);
        this.router.navigate(['/login']);
    }

    getToken(): string | null {
        return localStorage.getItem(this.TOKEN_KEY);
    }

    getRefreshToken(): string | null {
        return localStorage.getItem(this.REFRESH_TOKEN_KEY);
    }

    isAuthenticated(): boolean {
        const token = this.getToken();
        return !!token && !this.isTokenExpired(token);
    }

    private setTokens(accessToken: string, refreshToken: string): void {
        localStorage.setItem(this.TOKEN_KEY, accessToken);
        localStorage.setItem(this.REFRESH_TOKEN_KEY, refreshToken);
    }

    private setToken(accessToken: string): void {
        localStorage.setItem(this.TOKEN_KEY, accessToken);
    }

    private loadCurrentUser(): void {
        if (this.isAuthenticated()) {
            this.getCurrentUser().subscribe({
                next: (user) => this.currentUserSubject.next(user),
                error: () => this.logout()
            });
        }
    }

    private isTokenExpired(token: string): boolean {
        try {
            const payload = JSON.parse(atob(token.split('.')[1]));
            const exp = payload.exp * 1000;
            return Date.now() >= exp;
        } catch {
            return true;
        }
    }

    hasRole(role: string): boolean {
        const user = this.currentUserSubject.value;
        return user?.roles?.includes(role) || false;
    }

    hasAnyRole(roles: string[]): boolean {
        const user = this.currentUserSubject.value;
        return roles.some(role => user?.roles?.includes(role)) || false;
    }
}