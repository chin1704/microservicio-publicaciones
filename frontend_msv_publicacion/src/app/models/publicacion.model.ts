export interface Publicacion {
    id?: string;
    titulo: string;
    resumen: string;
    autor: AutorResponse;
    fechaPublicacion: Date;
    estado: EstadoPublicacion;
    version: number;
    palabrasClave: string[];
    tipo: TipoPublicacion;
    fechaCreacion?: Date;
    fechaActualizacion?: Date;
}

export interface Articulo extends Publicacion {
    revista: string;
    volumen: number;
    numero: number;
    paginaInicio: number;
    paginaFin: number;
    doi?: string;
}

export interface Libro extends Publicacion {
    editorial: string;
    isbn: string;
    numeroPaginas: number;
    edicion: number;
}

export interface AutorResponse {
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
    fechaCreacion: Date;
}

export interface Revision {
    id?: string;
    publicacion: Publicacion;
    revisor: AutorResponse;
    comentarios: string;
    estado: EstadoRevision;
    fechaAsignacion: Date;
    fechaCompletado?: Date;
}

export enum EstadoPublicacion {
    BORRADOR = 'BORRADOR',
    EN_REVISION = 'EN_REVISION',
    CAMBIOS_SOLICITADOS = 'CAMBIOS_SOLICITADOS',
    APROBADO = 'APROBADO',
    PUBLICADO = 'PUBLICADO',
    RETIRADO = 'RETIRADO'
}

export enum EstadoRevision {
    PENDIENTE = 'PENDIENTE',
    EN_PROCESO = 'EN_PROCESO',
    COMPLETADA = 'COMPLETADA',
    RECHAZADA = 'RECHAZADA'
}

export enum TipoPublicacion {
    ARTICULO = 'ARTICULO',
    LIBRO = 'LIBRO'
}


export interface CreateArticuloRequest {
    titulo: string;
    resumen: string;
    autorPrincipalId: string;
    palabrasClave: string[];
    
    revistaObjetivo: string;
    seccion: string;
    
    referenciasBibliograficas: string[];
    figuras: number;
    tablaFigurasMetadata: { [key: string]: FiguraMetadata };
    coAutoresIds: string[];
    metadatos: MetadatosArticulo;
    
    revista?: string;
    volumen?: number;
    numero?: number;
    paginaInicio?: number;
    paginaFin?: number;
    doi?: string;
}

export interface FiguraMetadata {
    titulo: string;
    descripcion: string;
    tipo: string;
}

export interface MetadatosArticulo {
    idioma: string;
    area_investigacion: string;
    financiamiento?: string;
    institucion: string;
}

export interface CreateLibroRequest {
    titulo: string;
    resumen: string;
    autorPrincipalId: string;
    palabrasClave: string[];
    coAutoresIds: string[]; 
    isbn: string;
    numeroPaginas: number;
    edicion: string; 
    capitulos: Capitulo[];
    metadatos: MetadatosLibro;
    
    editorial?: string;
}

export interface Capitulo {
    numero: number;
    titulo: string;
    pagina_inicio: number;
    pagina_fin: number;
    resumen: string;
}

export interface MetadatosLibro {
    idioma: string;
    area_investigacion: string;
    editorial: string;
    fecha_publicacion?: string; 
    formato?: string;
    precio?: string;
    categoria?: string;
}

export interface UpdateEstadoRequest {
    nuevoEstado: EstadoPublicacion;
}

export interface CreateRevisionRequest {
    publicacionId: string;
    revisorId: string;
}

export interface UpdateRevisionRequest {
    comentarios: string;
    estado: EstadoRevision;
}