import { Autor } from "./autor.model";

export interface LoginRequest {
    email: string;
    password: string;
}

export interface RegisterRequest {
    nombres: string;
    apellidos: string;
    email: string;
    password: string;
    afiliacion?: string;
    orcid?: string;
    biografia?: string;
    fotoUrl?: string;
}

export interface UpdateAutorRequest {
    nombres?: string;
    apellidos?: string;
    afiliacion?: string;
    orcid?: string;
    biografia?: string;
    fotoUrl?: string;
}

export interface AuthResponse {
    accessToken: string;
    refreshToken: string;
    tokenType: string;
    expiresIn: number;
    autorInfo: Autor;
}

export interface RefreshTokenRequest {
    refreshToken: string;
}

export interface ApiResponse<T> {
    message?: string;
    error?: string;
    autor?: T;
    autorId?: string;
}