import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AutorResponse } from '../../../../models/publicacion.model';
import { AuthService } from '../../../../services/auth.service';
import { Observable } from 'rxjs';
import { Autor } from '../../../../models/autor.model';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css']
})
export class NavbarComponent implements OnInit {
  currentUser: AutorResponse | null = null;
  isMenuOpen = false;

  constructor(private authService: AuthService) {}

  ngOnInit() {
    this.authService.getCurrentUser().subscribe({
      next: (user: Autor) => {
        this.currentUser = this.mapToAutorResponse(user);
      },
      error: (err) => {
        console.error('Error al obtener el usuario:', err);
        this.currentUser = null; 
      }
    });
  }

  canAccessAutores(): boolean {
    return this.authService.hasAnyRole(['ROLE_ADMIN', 'ROLE_EDITOR']);
  }

  canAccessPublicaciones(): boolean {
    return this.authService.hasAnyRole(['ROLE_AUTOR', 'ROLE_REVISOR', 'ROLE_EDITOR', 'ROLE_ADMIN', 'ROLE_LECTOR']);
  }

  getRoleLabels(): string {
    if (!this.currentUser?.roles) return '';
    
    const roleLabels: { [key: string]: string } = {
      'ROLE_ADMIN': 'Administrador',
      'ROLE_EDITOR': 'Editor',
      'ROLE_REVISOR': 'Revisor',
      'ROLE_AUTOR': 'Autor',
      'ROLE_LECTOR': 'Lector'
    };

    return this.currentUser.roles
      .map(role => roleLabels[role] || role)
      .join(', ');
  }

  toggleMenu() {
    this.isMenuOpen = !this.isMenuOpen;
  }

  logout() {
    this.authService.logout();
  }

  private mapToAutorResponse(user: Autor): AutorResponse {
    return {
      ...user,
      fechaCreacion: new Date(user.fechaCreacion), 
    };
  }
}
