import { Component, OnInit, ViewChild, TemplateRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Autor } from '../../../../models/autor.model';
import { AutorService } from '../../../../services/autor.service';
import { AuthService } from '../../../../services/auth.service';
import { AutorModalComponent } from '../../autor-modal/autor-modal/autor-modal.component';

@Component({
  selector: 'app-autor-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './autor-list.component.html',
  styleUrls: ['./autor-list.component.css']
})
export class AutorListComponent implements OnInit {
  autores: Autor[] = [];
  loading = false;
  error = '';
  searchTerm = '';
  filteredAutores: Autor[] = [];

  constructor(
    private autorService: AutorService,
    private authService: AuthService,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadAutores();
  }

  loadAutores(): void {
    this.loading = true;
    this.error = '';

    this.autorService.getAllAutores().subscribe({
      next: (autores) => {
        this.autores = autores;
        this.filteredAutores = autores;
        this.loading = false;
      },
      error: (error) => {
        this.error = error.error?.error || 'Error al cargar autores';
        this.loading = false;
        this.showSnackBar(this.error, 'error');
      }
    });
  }

  openCreateModal(): void {
    const dialogRef = this.dialog.open(AutorModalComponent, {
      width: '600px',
      data: { isEdit: false, autor: null }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.loadAutores();
        this.showSnackBar('Autor creado exitosamente', 'success');
      }
    });
  }

  openEditModal(autor: Autor): void {
    const dialogRef = this.dialog.open(AutorModalComponent, {
      width: '600px',
      data: { isEdit: true, autor: autor }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.loadAutores();
        this.showSnackBar('Autor actualizado exitosamente', 'success');
      }
    });
  }

  deleteAutor(autor: Autor): void {
    if (confirm(`¿Estás seguro de eliminar al autor ${autor.nombres} ${autor.apellidos}?`)) {
      this.autorService.deleteAutor(autor.id).subscribe({
        next: () => {
          this.loadAutores();
          this.showSnackBar('Autor eliminado exitosamente', 'success');
        },
        error: (error) => {
          const errorMsg = error.error?.error || 'Error al eliminar autor';
          this.showSnackBar(errorMsg, 'error');
        }
      });
    }
  }

  toggleStatus(autor: Autor): void {
    this.autorService.toggleAutorStatus(autor.id).subscribe({
      next: () => {
        this.loadAutores();
        const status = !autor.activo ? 'activado' : 'desactivado';
        this.showSnackBar(`Autor ${status} exitosamente`, 'success');
      },
      error: (error) => {
        const errorMsg = error.error?.error || 'Error al cambiar estado';
        this.showSnackBar(errorMsg, 'error');
      }
    });
  }

  filterAutores(): void {
    if (!this.searchTerm) {
      this.filteredAutores = this.autores;
    } else {
      const term = this.searchTerm.toLowerCase();
      this.filteredAutores = this.autores.filter(autor => 
        autor.nombres.toLowerCase().includes(term) ||
        autor.apellidos.toLowerCase().includes(term) ||
        autor.email.toLowerCase().includes(term) ||
        (autor.afiliacion && autor.afiliacion.toLowerCase().includes(term))
      );
    }
  }

  canCreateAutor(): boolean {
    return this.authService.hasRole('ROLE_ADMIN');
  }

  canEditAutor(autor: Autor): boolean {
    return this.authService.hasRole('ROLE_ADMIN') || 
           this.authService.getCurrentUserValue()?.id === autor.id;
  }

  canDeleteAutor(): boolean {
    return this.authService.hasRole('ROLE_ADMIN');
  }

  canToggleStatus(): boolean {
    return this.authService.hasRole('ROLE_ADMIN');
  }

  private showSnackBar(message: string, type: 'success' | 'error'): void {
    this.snackBar.open(message, 'Cerrar', {
      duration: 3000,
      panelClass: type === 'success' ? 'snack-success' : 'snack-error'
    });
  }
}