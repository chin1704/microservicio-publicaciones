import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, Router, NavigationEnd } from '@angular/router';
import { AuthService } from './services/auth.service';
import { filter } from 'rxjs/operators';
import { NavbarComponent } from './components/layout/navbar/navbar/navbar.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, NavbarComponent],
  template: `
    <div class="min-h-screen bg-gray-50">
      <app-navbar *ngIf="showNavbar"></app-navbar>
      <main [class.pt-16]="showNavbar">
        <router-outlet></router-outlet>
      </main>
    </div>
  `,
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'sistema-autores';
  showNavbar = false;

  constructor(private router: Router, private authService: AuthService) {
    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe((event: NavigationEnd) => {
        this.showNavbar = this.shouldShowNavbar(event.url);
      });
  }

  private shouldShowNavbar(url: string): boolean {
    const hideNavbarRoutes = ['/login', '/register'];
    return !hideNavbarRoutes.some(route => url.startsWith(route)) && this.authService.isAuthenticated();
  }
}