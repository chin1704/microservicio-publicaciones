import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { PublicacionService } from '../../../services/publicacion.service';
import { AutorResponse, Publicacion, EstadoPublicacion } from '../../../models/publicacion.model';
import { Autor } from '../../../models/autor.model';

interface EstadisticaDashboard {
  titulo: string;
  valor: number;
  icono: string;
  color: string;
  descripcion: string;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  currentUser: AutorResponse | null = null;
  estadisticas: EstadisticaDashboard[] = [];
  publicacionesRecientes: Publicacion[] = [];
  loading = true;
  error: string | null = null;

  constructor(
    private authService: AuthService,
    private publicacionService: PublicacionService
  ) {}

  ngOnInit() {
    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        this.currentUser = this.convertirAutorAAutorResponse(user);
        this.cargarDatos();
      },
      error: () => {
        this.error = 'No se pudo obtener la información del usuario.';
        this.loading = false;
      }
    });
  }

  convertirAutorAAutorResponse(autor: Autor): AutorResponse {
    return {
      ...autor,
      fechaCreacion: new Date(autor.fechaCreacion) 
    };
  }

  cargarDatos() {
    this.loading = true;
    this.error = null;

    const request = this.canViewAllPublications() 
      ? this.publicacionService.obtenerTodasPublicaciones()
      : this.publicacionService.obtenerPublicacionesPorAutor(this.currentUser!.id);

    request.subscribe({
      next: (publicaciones) => {
        this.generarEstadisticas(publicaciones);
        this.publicacionesRecientes = publicaciones
          .sort((a, b) => new Date(b.fechaCreacion!).getTime() - new Date(a.fechaCreacion!).getTime())
          .slice(0, 5);
        this.loading = false;
      },
      error: (error) => {
        this.error = 'Error al cargar los datos: ' + (error.error?.message || error.message);
        this.loading = false;
      }
    });
  }

  generarEstadisticas(publicaciones: Publicacion[]) {
    const totalPublicaciones = publicaciones.length;
    const articulos = publicaciones.filter(p => p.tipo === 'ARTICULO').length;
    const libros = publicaciones.filter(p => p.tipo === 'LIBRO').length;
    const publicadas = publicaciones.filter(p => p.estado === EstadoPublicacion.PUBLICADO).length;
    const enRevision = publicaciones.filter(p => p.estado === EstadoPublicacion.EN_REVISION).length;
    const borradores = publicaciones.filter(p => p.estado === EstadoPublicacion.BORRADOR).length;

    this.estadisticas = [
      {
        titulo: 'Total Publicaciones',
        valor: totalPublicaciones,
        icono: 'fas fa-file-alt',
        color: 'border-blue-500',
        descripcion: `${articulos} artículos, ${libros} libros`
      },
      {
        titulo: 'Publicadas',
        valor: publicadas,
        icono: 'fas fa-globe',
        color: 'border-green-500',
        descripcion: 'Disponibles públicamente'
      },
      {
        titulo: 'En Revisión',
        valor: enRevision,
        icono: 'fas fa-search',
        color: 'border-yellow-500',
        descripcion: 'Esperando evaluación'
      },
      {
        titulo: 'Borradores',
        valor: borradores,
        icono: 'fas fa-edit',
        color: 'border-gray-500',
        descripcion: 'En desarrollo'
      }
    ];
  }


  canCreatePublications(): boolean {
    return this.authService.hasAnyRole(['ROLE_AUTOR', 'ROLE_ADMIN']);
  }

  canAccessAutores(): boolean {
    return this.authService.hasAnyRole(['ROLE_ADMIN', 'ROLE_EDITOR']);
  }

  canViewAllPublications(): boolean {
    return this.authService.hasAnyRole(['ROLE_EDITOR', 'ROLE_ADMIN']);
  }

  getRoleLabel(role: string): string {
    const roleLabels: { [key: string]: string } = {
      'ROLE_ADMIN': 'Administrador',
      'ROLE_EDITOR': 'Editor',
      'ROLE_REVISOR': 'Revisor',
      'ROLE_AUTOR': 'Autor',
      'ROLE_LECTOR': 'Lector'
    };
    return roleLabels[role] || role;
  }

  getEstadoColor(estado: EstadoPublicacion): string {
    return this.publicacionService.getEstadoColor(estado);
  }

  getEstadoLabel(estado: EstadoPublicacion): string {
    const labels: { [key: string]: string } = {
      'BORRADOR': 'Borrador',
      'EN_REVISION': 'En Revisión',
      'CAMBIOS_SOLICITADOS': 'Cambios Solicitados',
      'APROBADO': 'Aprobado',
      'PUBLICADO': 'Publicado',
      'RETIRADO': 'Retirado'
    };
    return labels[estado] || estado;
  }

  formatFecha(fecha: Date | string | undefined): string {
    if (!fecha) return '';
    const date = typeof fecha === 'string' ? new Date(fecha) : fecha;
    return date.toLocaleDateString('es-ES', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  }
}
