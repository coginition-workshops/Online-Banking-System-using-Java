import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="d-flex" style="min-height: 100vh;">
      <!-- Sidebar -->
      <nav class="sidebar bg-dark text-white p-0" style="width: 250px; min-height: 100vh;">
        <div class="p-3 border-bottom border-secondary">
          <h5 class="mb-0 text-center">
            <i class="bi bi-shop"></i> Ikkulath Fashions
          </h5>
        </div>
        <ul class="nav flex-column mt-2">
          <li class="nav-item">
            <a class="nav-link text-white" routerLink="/dashboard" routerLinkActive="active">
              <i class="bi bi-speedometer2 me-2"></i> Dashboard
            </a>
          </li>
          <li class="nav-item">
            <a class="nav-link text-white" routerLink="/sales" routerLinkActive="active">
              <i class="bi bi-cart-check me-2"></i> Sales
            </a>
          </li>
          <li class="nav-item">
            <a class="nav-link text-white" routerLink="/sales-return" routerLinkActive="active">
              <i class="bi bi-arrow-return-left me-2"></i> Sales Return
            </a>
          </li>
          <li class="nav-item">
            <a class="nav-link text-white" routerLink="/purchase" routerLinkActive="active">
              <i class="bi bi-bag me-2"></i> Purchase
            </a>
          </li>
          <li class="nav-item">
            <a class="nav-link text-white" routerLink="/purchase-return" routerLinkActive="active">
              <i class="bi bi-arrow-return-right me-2"></i> Purchase Return
            </a>
          </li>
          <li class="nav-item">
            <a class="nav-link text-white" routerLink="/stock" routerLinkActive="active">
              <i class="bi bi-box-seam me-2"></i> Stock
            </a>
          </li>
          <li class="nav-item">
            <a class="nav-link text-white" routerLink="/employee-salary" routerLinkActive="active">
              <i class="bi bi-people me-2"></i> Employee Salary
            </a>
          </li>
          <li class="nav-item">
            <a class="nav-link text-white" routerLink="/billing" routerLinkActive="active">
              <i class="bi bi-receipt me-2"></i> Billing
            </a>
          </li>
        </ul>
      </nav>

      <!-- Main Content -->
      <div class="flex-grow-1 d-flex flex-column">
        <!-- Top Navbar -->
        <nav class="navbar navbar-expand navbar-light bg-white shadow-sm px-4">
          <span class="navbar-brand mb-0 h6 text-muted">
            <i class="bi bi-shop"></i> Ikkulath Fashions Management
          </span>
          <div class="ms-auto d-flex align-items-center">
            <span class="me-3 text-muted">
              <i class="bi bi-person-circle me-1"></i>
              {{ currentUser?.fullName }} ({{ currentUser?.role }})
            </span>
            <button class="btn btn-outline-danger btn-sm" (click)="logout()">
              <i class="bi bi-box-arrow-right me-1"></i> Logout
            </button>
          </div>
        </nav>

        <!-- Page Content -->
        <div class="p-4 flex-grow-1 bg-light">
          <router-outlet></router-outlet>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .sidebar .nav-link {
      padding: 10px 20px;
      border-left: 3px solid transparent;
      transition: all 0.2s;
    }
    .sidebar .nav-link:hover, .sidebar .nav-link.active {
      background-color: rgba(255,255,255,0.1);
      border-left-color: #0d6efd;
    }
  `]
})
export class LayoutComponent {
  currentUser: any = null;

  constructor(private authService: AuthService, private router: Router) {
    this.currentUser = this.authService.getCurrentUser();
    this.authService.currentUser$.subscribe(user => this.currentUser = user);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
