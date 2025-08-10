  import { Component, OnInit, OnDestroy } from '@angular/core';
  import { CommonModule } from '@angular/common';
  import { FormsModule } from '@angular/forms';
  import { Router } from '@angular/router';
  import { PublicacionService } from '../../../services/publicacion.service';
  import { AuthService } from '../../../services/auth.service';
  import { Publicacion, EstadoPublicacion, TipoPublicacion } from '../../../models/publicacion.model';
  import { Autor } from '../../../models/autor.model';
  import { Subject, takeUntil } from 'rxjs';
  import { CrearArticuloComponent } from "../crear-articulo/crear-articulo.component";
  import { CrearLibroComponent } from "../crear-libro/crear-libro.component";

  @Component({
    selector: 'app-publicacion-list',
    standalone: true,
    imports: [
      CommonModule,
      FormsModule,
      CrearArticuloComponent,
      CrearLibroComponent
    ],
    templateUrl: './publicacion-list.component.html'
  })
  export class PublicacionListComponent implements OnInit, OnDestroy {
    private destroy$ = new Subject<void>();

    publicaciones: Publicacion[] = [];
    publicacionesFiltradas: Publicacion[] = [];
    loading = true;
    error: string | null = null;
    currentUser: Autor | null = null;

    // Filtros
    filtroEstado = '';
    filtroTipo = '';
    busqueda = '';

    // UI State
    showCreateModal = false;
    tipoPublicacion: TipoPublicacion = TipoPublicacion.ARTICULO;

    estadosDisponibles = Object.values(EstadoPublicacion);

    constructor(
      private publicacionService: PublicacionService,
      private authService: AuthService,
      private router: Router
    ) { }

    ngOnInit() {

      this.authService.currentUser$.pipe(
        takeUntil(this.destroy$)
      ).subscribe({
        next: (user) => {
          this.currentUser = user;
          console.log("Usuario cargado:", this.currentUser);
          this.cargarPublicaciones(); 
        },
        error: (error) => {
          console.error('Error al cargar usuario:', error);
          this.error = 'Error al cargar información del usuario';
          this.loading = false;
        }
      });
    }

    ngOnDestroy() {
      this.destroy$.next();
      this.destroy$.complete();
    }

    private loadCurrentUser() {
      console.log("dfdfdfdddddd")
      this.authService.getCurrentUser()
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (user) => {
            this.currentUser = user;
            console.log("dfdfdf")
            console.log(this.currentUser)
          },
          error: (error) => {
            console.error('Error al cargar usuario:', error);
            this.error = 'Error al cargar información del usuario';
            this.loading = false;
          }
        });
    }

  

  cargarPublicaciones() {
    this.loading = true;
    this.error = null;

    if (!this.currentUser) {
      this.error = 'No se ha encontrado el usuario. Por favor, inicia sesión.';
      this.loading = false;
      return;
    }

    const loadObservable = this.canViewAllPublications()
      ? this.publicacionService.obtenerTodasPublicaciones()
      : this.publicacionService.obtenerPublicacionesPorAutor(this.currentUser.id);

    loadObservable
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (publicaciones) => {
          this.publicaciones = publicaciones;
          this.aplicarFiltros();
          this.loading = false;
        },
        error: (error) => {
          console.error('Error al cargar publicaciones:', error);
          this.error = 'Error al cargar las publicaciones. Por favor, intenta nuevamente.';
          this.loading = false;
        }
      });
  }


  aplicarFiltros() {
    let filtradas = [...this.publicaciones];

    // Filtrar por estado
    if (this.filtroEstado) {
      filtradas = filtradas.filter(p => p.estado === this.filtroEstado);
    }

    // Filtrar por tipo
    if (this.filtroTipo) {
      filtradas = filtradas.filter(p => p.tipo === this.filtroTipo);
    }

    // Filtrar por búsqueda en título
    if (this.busqueda.trim()) {
      const searchTerm = this.busqueda.toLowerCase().trim();
      filtradas = filtradas.filter(p =>
        p.titulo.toLowerCase().includes(searchTerm) ||
        p.resumen?.toLowerCase().includes(searchTerm)
      );
    }

    this.publicacionesFiltradas = filtradas;
  }

  canCreatePublications(): boolean {
    return this.hasAnyRole(['ROLE_AUTOR', 'ROLE_ADMIN']);
  }

  canViewAllPublications(): boolean {
    return this.hasAnyRole(['ROLE_EDITOR', 'ROLE_ADMIN']);
  }

  canEditPublication(publicacion: Publicacion): boolean {
    return this.hasRole('ROLE_ADMIN') ||
      (this.hasRole('ROLE_AUTOR') && publicacion.autor.id === this.currentUser?.id);
  }

  canChangeStatus(publicacion: Publicacion): boolean {
    return this.hasAnyRole(['ROLE_REVISOR', 'ROLE_EDITOR', 'ROLE_ADMIN']);
  }

  private hasRole(role: string): boolean {
    return this.currentUser?.roles?.includes(role) || false;
  }

  private hasAnyRole(roles: string[]): boolean {
    return roles.some(role => this.hasRole(role));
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

  irACrearPublicacion() {
    this.showCreateModal = false;

    // Navegar según el tipo de publicación seleccionada
    if (this.tipoPublicacion === TipoPublicacion.ARTICULO) {
      this.router.navigate(['/publicaciones/crear-articulo']);
    } else if (this.tipoPublicacion === TipoPublicacion.LIBRO) {
      this.router.navigate(['/publicaciones/crear-libro']);
    }
  }

  verDetalles(publicacion: Publicacion) {
    this.router.navigate(['/publicacio_detalle', publicacion.id]);
  }

  editarPublicacion(publicacion: Publicacion) {
    if (publicacion.tipo === TipoPublicacion.ARTICULO) {
      this.router.navigate(['/publicaciones/editar-articulo', publicacion.id]);
    } else {
      this.router.navigate(['/publicaciones/editar-libro', publicacion.id]);
    }
  }

  // Método para manejar la creación desde los componentes hijo
  onPublicacionCreated() {
    this.showCreateModal = false;
    this.cargarPublicaciones(); // Recargar la lista
  }

  // Método para cancelar la creación
  cancelarCreacion() {
    this.showCreateModal = false;
    this.tipoPublicacion = TipoPublicacion.ARTICULO; // Reset al valor por defecto
  }

  getEstadoLabel(estado: EstadoPublicacion): string {
    switch (estado) {
      case EstadoPublicacion.BORRADOR:
        return 'Borrador';
      case EstadoPublicacion.EN_REVISION:
        return 'En Revisión';
      case EstadoPublicacion.CAMBIOS_SOLICITADOS:
        return 'Cambios Solicitados';
      case EstadoPublicacion.APROBADO:
        return 'Aprobado';
      case EstadoPublicacion.PUBLICADO:
        return 'Publicado';
      case EstadoPublicacion.RETIRADO:
        return 'Retirado';
      default:
        return 'Estado desconocido';
    }
  }

  getEstadoClass(estado: EstadoPublicacion): string {
    switch (estado) {
      case EstadoPublicacion.BORRADOR:
        return 'badge bg-secondary';
      case EstadoPublicacion.EN_REVISION:
        return 'badge bg-warning';
      case EstadoPublicacion.CAMBIOS_SOLICITADOS:
        return 'badge bg-danger';
      case EstadoPublicacion.APROBADO:
        return 'badge bg-success';
      case EstadoPublicacion.PUBLICADO:
        return 'badge bg-primary';
      case EstadoPublicacion.RETIRADO:
        return 'badge bg-dark';
      default:
        return 'badge bg-light';
    }
  }
}