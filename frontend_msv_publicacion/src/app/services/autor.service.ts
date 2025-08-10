import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { RegisterRequest, UpdateAutorRequest, ApiResponse } from '../models/auth.model';
import { Autor } from '../models/autor.model';

@Injectable({
    providedIn: 'root'
})
export class AutorService {
    private readonly API_URL = 'http://localhost:8080/api/autor';

    constructor(private http: HttpClient) { }

    createAutor(autorData: RegisterRequest): Observable<ApiResponse<Autor>> {
        return this.http.post<ApiResponse<Autor>>(`${this.API_URL}/create`, autorData).pipe(
            catchError(error => {
                console.error('Error creando autor:', error);
                return throwError(() => error);
            })
        );
    }

    getAllAutores(): Observable<Autor[]> {
        return this.http.get<Autor[]>(`${this.API_URL}/all`).pipe(
            catchError(error => {
                console.error('Error obteniendo autores:', error);
                return throwError(() => error);
            })
        );
    }

    getAutorById(id: string): Observable<Autor> {
        return this.http.get<Autor>(`${this.API_URL}/search/${id}`).pipe(
            catchError(error => {
                console.error('Error obteniendo autor:', error);
                return throwError(() => error);
            })
        );
    }

    updateAutor(id: string, autorData: UpdateAutorRequest): Observable<ApiResponse<Autor>> {
        return this.http.put<ApiResponse<Autor>>(`${this.API_URL}/update/${id}`, autorData).pipe(
            catchError(error => {
                console.error('Error actualizando autor:', error);
                return throwError(() => error);
            })
        );
    }

    deleteAutor(id: string): Observable<{ message: string }> {
        return this.http.delete<{ message: string }>(`${this.API_URL}/delete/${id}`).pipe(
            catchError(error => {
                console.error('Error eliminando autor:', error);
                return throwError(() => error);
            })
        );
    }

    toggleAutorStatus(id: string): Observable<ApiResponse<Autor>> {
        return this.http.put<ApiResponse<Autor>>(`${this.API_URL}/toggle-status/${id}`, {}).pipe(
            catchError(error => {
                console.error('Error cambiando estado del autor:', error);
                return throwError(() => error);
            })
        );
    }
}