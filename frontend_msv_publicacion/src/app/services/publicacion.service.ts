import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
    Publicacion,
    Articulo,
    Libro,
    Revision,
    EstadoPublicacion,
    EstadoRevision,
    CreateArticuloRequest,
    CreateLibroRequest,
    CreateRevisionRequest,
    UpdateRevisionRequest
} from '../models/publicacion.model';

@Injectable({
    providedIn: 'root'
})
export class PublicacionService {
    private apiUrl = 'http://localhost:8080/api';

    constructor(private http: HttpClient) { }

    private getHeaders(): HttpHeaders {
        const token = localStorage.getItem('accessToken');
        return new HttpHeaders({
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        });
    }

    crearArticulo(articulo: CreateArticuloRequest): Observable<Articulo> {
        return this.http.post<Articulo>(
            `${this.apiUrl}/publicaciones/articulos`,
            articulo,
            { headers: this.getHeaders() }
        );
    }

    crearLibro(libro: CreateLibroRequest): Observable<Libro> {
        return this.http.post<Libro>(
            `${this.apiUrl}/publicaciones/libros`,
            libro,
            { headers: this.getHeaders() }
        );
    }

    obtenerTodasPublicaciones(): Observable<Publicacion[]> {
        return this.http.get<Publicacion[]>(
            `${this.apiUrl}/publicaciones/all`,
            { headers: this.getHeaders() }
        );
    }

    obtenerPublicacionPorId(id: string): Observable<Publicacion> {
        return this.http.get<Publicacion>(
            `${this.apiUrl}/publicaciones/${id}`,
            { headers: this.getHeaders() }
        );
    }

    obtenerPublicacionesPorAutor(autorId: string): Observable<Publicacion[]> {
        return this.http.get<Publicacion[]>(
            `${this.apiUrl}/publicaciones/autor/${autorId}`,
            { headers: this.getHeaders() }
        );
    }

    obtenerPublicacionesPorEstado(estado: EstadoPublicacion): Observable<Publicacion[]> {
        return this.http.get<Publicacion[]>(
            `${this.apiUrl}/publicaciones/estado/${estado}`,
            { headers: this.getHeaders() }
        );
    }

    cambiarEstado(id: string, nuevoEstado: EstadoPublicacion): Observable<Publicacion> {
        const params = new HttpParams().set('nuevoEstado', nuevoEstado);
        return this.http.put<Publicacion>(
            `${this.apiUrl}/publicaciones/${id}/estado`,
            null,
            {
                headers: this.getHeaders(),
                params: params
            }
        );
    }

    incrementarVersion(id: string): Observable<Publicacion> {
        return this.http.put<Publicacion>(
            `${this.apiUrl}/publicaciones/${id}/incrementar-version`,
            null,
            { headers: this.getHeaders() }
        );
    }

    obtenerArticulosPorRevista(revista: string): Observable<Articulo[]> {
        return this.http.get<Articulo[]>(
            `${this.apiUrl}/publicaciones/articulos/revista/${revista}`,
            { headers: this.getHeaders() }
        );
    }

    obtenerLibrosPorIsbn(isbn: string): Observable<Libro[]> {
        return this.http.get<Libro[]>(
            `${this.apiUrl}/publicaciones/libros/isbn/${isbn}`,
            { headers: this.getHeaders() }
        );
    }

    crearRevision(request: CreateRevisionRequest): Observable<Revision> {
        const params = new HttpParams()
            .set('publicacionId', request.publicacionId)
            .set('revisorId', request.revisorId);

        return this.http.post<Revision>(
            `${this.apiUrl}/revisiones/crear`,
            null,
            {
                headers: this.getHeaders(),
                params: params
            }
        );
    }

    actualizarRevision(
        revisionId: string,
        comentarios: string,
        estado: EstadoRevision
    ): Observable<Revision> {
        const params = new HttpParams()
            .set('comentarios', comentarios)
            .set('estado', estado);

        return this.http.put<Revision>(
            `${this.apiUrl}/revisiones/${revisionId}`,
            null,
            {
                headers: this.getHeaders(),
                params: params
            }
        );
    }

    obtenerRevisionesPorPublicacion(publicacionId: string): Observable<Revision[]> {
        return this.http.get<Revision[]>(
            `${this.apiUrl}/revisiones/publicacion/${publicacionId}`,
            { headers: this.getHeaders() }
        );
    }

    getEstadoColor(estado: EstadoPublicacion): string {
        switch (estado) {
            case EstadoPublicacion.BORRADOR:
                return 'bg-gray-100 text-gray-800';
            case EstadoPublicacion.EN_REVISION:
                return 'bg-yellow-100 text-yellow-800';
            case EstadoPublicacion.CAMBIOS_SOLICITADOS:
                return 'bg-orange-100 text-orange-800';
            case EstadoPublicacion.APROBADO:
                return 'bg-green-100 text-green-800';
            case EstadoPublicacion.PUBLICADO:
                return 'bg-blue-100 text-blue-800';
            case EstadoPublicacion.RETIRADO:
                return 'bg-red-100 text-red-800';
            default:
                return 'bg-gray-100 text-gray-800';
        }
    }

    getEstadoIcon(estado: EstadoPublicacion): string {
        switch (estado) {
            case EstadoPublicacion.BORRADOR:
                return 'fas fa-file-alt';
            case EstadoPublicacion.EN_REVISION:
                return 'fas fa-search';
            case EstadoPublicacion.CAMBIOS_SOLICITADOS:
                return 'fas fa-exclamation-triangle';
            case EstadoPublicacion.APROBADO:
                return 'fas fa-check-circle';
            case EstadoPublicacion.PUBLICADO:
                return 'fas fa-globe';
            case EstadoPublicacion.RETIRADO:
                return 'fas fa-times-circle';
            default:
                return 'fas fa-file';
        }
    }
}