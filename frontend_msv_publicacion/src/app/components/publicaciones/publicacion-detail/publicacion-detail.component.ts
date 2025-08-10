import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { PublicacionService } from '../../../services/publicacion.service';
import { Publicacion, Articulo, Libro, TipoPublicacion, EstadoPublicacion } from '../../../models/publicacion.model';

@Component({
  selector: 'app-publicacion-detail',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './publicacion-detail.component.html',
  styleUrls: ['./publicacion-detail.component.css']
})
export class PublicacionDetailComponent implements OnInit {
  publicacion: any = null; // Cambio temporal a any para manejar la estructura real del API
  loading = true;
  error: string | null = null;
  publicacionId: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private publicacionService: PublicacionService
  ) {}

  ngOnInit() {
    this.publicacionId = this.route.snapshot.paramMap.get('id');
    if (this.publicacionId) {
      this.cargarPublicacion();
    } else {
      this.error = 'ID de publicación no válido';
      this.loading = false;
    }
  }

  cargarPublicacion() {
    if (!this.publicacionId) return;

    this.loading = true;
    this.error = null;

    this.publicacionService.obtenerPublicacionPorId(this.publicacionId).subscribe({
      next: (publicacion) => {
        this.publicacion = publicacion;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error al cargar publicación:', error);
        this.error = error.error?.message || 'Error al cargar la publicación';
        this.loading = false;
      }
    });
  }

  volver() {
    this.router.navigate(['/publicaciones']);
  }

  formatFecha(fecha: string | Date): string {
    const date = new Date(fecha);
    return date.toLocaleDateString('es-ES', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  }

  getEstadoLabel(estado: EstadoPublicacion | string): string {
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

  getEstadoClass(estado: EstadoPublicacion | string): string {
    const classes: { [key: string]: string } = {
      'BORRADOR': 'badge bg-secondary',
      'EN_REVISION': 'badge bg-warning text-dark',
      'CAMBIOS_SOLICITADOS': 'badge bg-info',
      'APROBADO': 'badge bg-success',
      'PUBLICADO': 'badge bg-primary',
      'RETIRADO': 'badge bg-danger'
    };
    return classes[estado] || 'badge bg-secondary';
  }

  getIdiomaLabel(idioma: string): string {
    const idiomas: { [key: string]: string } = {
      'es': 'Español',
      'en': 'Inglés',
      'pt': 'Portugués',
      'fr': 'Francés'
    };
    return idiomas[idioma] || idioma;
  }

  // Métodos para acceder a los metadatos específicos
  getMetadato(key: string): string | undefined {
    return this.publicacion?.metadatos?.[key];
  }

  // Verificación de tipo
  isArticulo(): boolean {
    return this.publicacion?.tipo === 'ARTICULO';
  }

  isLibro(): boolean {
    return this.publicacion?.tipo === 'LIBRO';
  }

  getObjectKeys(obj: any): string[] {
    return obj ? Object.keys(obj) : [];
  }
}
