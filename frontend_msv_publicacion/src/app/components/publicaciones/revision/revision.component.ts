import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { PublicacionService } from '../../../services/publicacion.service';
import { AutorService } from '../../../services/autor.service';
import { AuthService } from '../../../services/auth.service';
import { 
  Revision, 
  Publicacion, 
  AutorResponse, 
  EstadoRevision,
  CreateRevisionRequest 
} from '../../../models/publicacion.model';
import { Autor } from '../../../models/autor.model';

@Component({
  selector: 'app-revision',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './revision.component.html'
})
export class RevisionComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();
  
  publicacionId!: string;
  publicacion: Publicacion | null = null;
  revisiones: Revision[] = [];
  revisoresDisponibles: Autor[] = [];
  currentUser: Autor | null = null;
  
  loading = true;
  error: string | null = null;
  creandoRevision = false;
  actualizandoRevision: string | null = null;

  nuevaRevisionForm!: FormGroup;
  revisionForms: { [key: string]: FormGroup } = {};

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private formBuilder: FormBuilder,
    private publicacionService: PublicacionService,
    private autorService: AutorService,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.publicacionId = this.route.snapshot.params['id'];
    this.initForms();
    this.loadCurrentUser();
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadCurrentUser() {
    // Suscribirse al observable del usuario actual
    this.authService.currentUser$
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (user) => {
          this.currentUser = user;
          if (user) {
            this.cargarDatos();
          } else {
            // Si no hay usuario, obtenerlo del servidor
            this.authService.getCurrentUser()
              .pipe(takeUntil(this.destroy$))
              .subscribe({
                next: (user) => {
                  this.currentUser = user;
                  this.cargarDatos();
                },
                error: (error) => {
                  console.error('Error al obtener usuario actual:', error);
                  this.error = 'Error al obtener información del usuario';
                  this.router.navigate(['/login']);
                }
              });
          }
        },
        error: (error) => {
          console.error('Error en currentUser$:', error);
          this.error = 'Error al obtener información del usuario';
        }
      });
  }

  initForms() {
    this.nuevaRevisionForm = this.formBuilder.group({
      revisorId: ['', [Validators.required]]
    });
  }

  getRevisionForm(revisionId: string): FormGroup {
    if (!this.revisionForms[revisionId]) {
      const revision = this.revisiones.find(r => r.id === revisionId);
      this.revisionForms[revisionId] = this.formBuilder.group({
        comentarios: [revision?.comentarios || '', [Validators.required]],
        estado: [revision?.estado || 'PENDIENTE', [Validators.required]]
      });
    }
    return this.revisionForms[revisionId];
  }

  cargarDatos() {
    this.loading = true;
    this.error = null;

    // Cargar publicación
    this.publicacionService.obtenerPublicacionPorId(this.publicacionId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (publicacion) => {
          this.publicacion = publicacion;
          this.cargarRevisiones();
          //this.cargarRevisores();
        },
        error: (error) => {
          this.error = 'Error al cargar la publicación: ' + (error.error?.message || error.message);
          this.loading = false;
        }
      });
  }

  cargarRevisiones() {
    this.publicacionService.obtenerRevisionesPorPublicacion(this.publicacionId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (revisiones) => {
          this.revisiones = revisiones;
          // Inicializar formularios para cada revisión
          revisiones.forEach(revision => {
            if (revision.id) {
              this.getRevisionForm(revision.id);
            }
          });
        },
        error: (error) => {
          console.error('Error al cargar revisiones:', error);
          this.error = 'Error al cargar las revisiones';
        }
      });
  }

 

  crearRevision() {
    if (this.nuevaRevisionForm.valid && !this.creandoRevision) {
      this.creandoRevision = true;
      this.error = null;

      const request: CreateRevisionRequest = {
        publicacionId: this.publicacionId,
        revisorId: this.nuevaRevisionForm.get('revisorId')?.value
      };

      this.publicacionService.crearRevision(request)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (revision) => {
            this.revisiones.push(revision);
            this.nuevaRevisionForm.reset();
            //this.cargarRevisores(); // Recargar para actualizar disponibles
            this.creandoRevision = false;
          },
          error: (error) => {
            this.error = 'Error al crear la revisión: ' + (error.error?.message || error.message);
            this.creandoRevision = false;
          }
        });
    }
  }

  actualizarRevision(revision: Revision) {
    if (!revision.id) {
      this.error = 'ID de revisión no válido';
      return;
    }

    const form = this.getRevisionForm(revision.id);
    if (form.valid && this.actualizandoRevision !== revision.id) {
      this.actualizandoRevision = revision.id;
      this.error = null;

      this.publicacionService.actualizarRevision(
        revision.id,
        form.get('comentarios')?.value,
        form.get('estado')?.value
      )
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (revisionActualizada) => {
          const index = this.revisiones.findIndex(r => r.id === revision.id);
          if (index !== -1) {
            this.revisiones[index] = revisionActualizada;
          }
          this.actualizandoRevision = null;
        },
        error: (error) => {
          this.error = 'Error al actualizar la revisión: ' + (error.error?.message || error.message);
          this.actualizandoRevision = null;
        }
      });
    }
  }

  canCreateRevision(): boolean {
    if (!this.currentUser) return false;
    return this.hasAnyRole(['ROLE_EDITOR', 'ROLE_ADMIN']);
  }

  canUpdateRevision(revision: Revision): boolean {
    if (!this.currentUser) return false;
    
    return this.hasRole('ROLE_ADMIN') ||
           (this.hasRole('ROLE_REVISOR') && revision.revisor.id === this.currentUser.id) ||
           this.hasRole('ROLE_EDITOR');
  }

  private hasRole(role: string): boolean {
    return this.currentUser?.roles?.includes(role) || false;
  }

  private hasAnyRole(roles: string[]): boolean {
    return roles.some(role => this.hasRole(role));
  }

  volver() {
    this.router.navigate(['/publicaciones']);
  }

  // Métodos auxiliares para estados
  getEstadoColor(estado: string): string {
    return this.publicacionService.getEstadoColor(estado as any);
  }

  getEstadoIcon(estado: string): string {
    return this.publicacionService.getEstadoIcon(estado as any);
  }

  getEstadoLabel(estado: string): string {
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

  getEstadoRevisionColor(estado: EstadoRevision): string {
    switch (estado) {
      case EstadoRevision.PENDIENTE:
        return 'bg-yellow-100 text-yellow-800';
      case EstadoRevision.EN_PROCESO:
        return 'bg-blue-100 text-blue-800';
      case EstadoRevision.COMPLETADA:
        return 'bg-green-100 text-green-800';
      case EstadoRevision.RECHAZADA:
        return 'bg-red-100 text-red-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  }

  getEstadoRevisionIcon(estado: EstadoRevision): string {
    switch (estado) {
      case EstadoRevision.PENDIENTE:
        return 'fas fa-clock';
      case EstadoRevision.EN_PROCESO:
        return 'fas fa-cog fa-spin';
      case EstadoRevision.COMPLETADA:
        return 'fas fa-check-circle';
      case EstadoRevision.RECHAZADA:
        return 'fas fa-times-circle';
      default:
        return 'fas fa-question-circle';
    }
  }

  getEstadoRevisionLabel(estado: EstadoRevision): string {
    switch (estado) {
      case EstadoRevision.PENDIENTE:
        return 'Pendiente';
      case EstadoRevision.EN_PROCESO:
        return 'En Proceso';
      case EstadoRevision.COMPLETADA:
        return 'Completada';
      case EstadoRevision.RECHAZADA:
        return 'Rechazada';
      default:
        return estado;
    }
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