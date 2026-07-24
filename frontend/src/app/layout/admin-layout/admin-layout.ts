import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { BrandLogoComponent } from '../../shared/components/brand-logo/brand-logo';
import { BreadcrumbsComponent } from '../../shared/components/breadcrumbs/breadcrumbs';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatToolbarModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    BrandLogoComponent,
    BreadcrumbsComponent,
  ],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.scss',
})
export class AdminLayoutComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly links = [
    { path: '/admin', label: 'Dashboard', icon: 'dashboard', exact: true },
    { path: '/admin/users', label: 'Users', icon: 'group', exact: false },
    { path: '/admin/listings', label: 'Listings', icon: 'directions_car', exact: false },
    { path: '/admin/auctions', label: 'Auctions', icon: 'gavel', exact: false },
    { path: '/admin/reports', label: 'Sales report', icon: 'insights', exact: false },
    { path: '/admin/disputes', label: 'Disputes', icon: 'balance', exact: false },
    { path: '/admin/fees', label: 'Fee schedule', icon: 'payments', exact: false },
    { path: '/admin/finance', label: 'Finance', icon: 'account_balance', exact: false },
  ];

  ngOnInit(): void {
    if (!this.auth.isAuthenticated()) {
      void this.router.navigate(['/auth/login'], { queryParams: { returnUrl: '/admin' } });
      return;
    }
    if (!this.auth.isAdmin()) {
      void this.router.navigate(['/']);
    }
  }
}
