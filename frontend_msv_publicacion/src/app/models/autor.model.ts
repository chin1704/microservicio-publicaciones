export interface Autor {
    id: string;
    nombres: string;
    apellidos: string;
    email: string;
    afiliacion?: string;
    orcid?: string;
    biografia?: string;
    fotoUrl?: string;
    roles: string[];
    activo: boolean;
    fechaCreacion: string;
}