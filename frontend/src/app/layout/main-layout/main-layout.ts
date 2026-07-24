import { Component, effect, HostListener, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { MatBadgeModule } from '@angular/material/badge';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { BrandLogoComponent } from '../../shared/components/brand-logo/brand-logo';
import { BreadcrumbsComponent } from '../../shared/components/breadcrumbs/breadcrumbs';
import { AuthService } from '../../core/auth/auth.service';
import { CartService } from '../../core/services/cart.service';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    ReactiveFormsModule,
    MatButtonModule,
    MatIconModule,
    MatBadgeModule,
    BrandLogoComponent,
    BreadcrumbsComponent,
  ],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.scss',
})
export class MainLayoutComponent {
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);
  readonly cart = inject(CartService);

  readonly keyword = new FormControl('', { nonNullable: true });
  readonly menuOpen = signal(false);

  constructor() {
    this.syncKeywordFromUrl(this.router.url);

    this.router.events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe((e) => {
      this.closeMenu();
      this.syncKeywordFromUrl(e.urlAfterRedirects);
    });

    effect(() => {
      if (this.auth.isAuthenticated()) {
        this.cart.load().subscribe();
      }
    });
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.closeMenu();
  }

  toggleMenu(): void {
    this.menuOpen.update((open) => !open);
  }

  closeMenu(): void {
    this.menuOpen.set(false);
  }

  /** Prefer client routing; native GET to /search still works if JS is late. */
  submitSearch(event: Event): void {
    event.preventDefault();
    event.stopPropagation();
    const q = this.keyword.value.trim();
    this.closeMenu();
    void this.router.navigate(['/search'], {
      queryParams: q ? { q } : {},
    });
  }

  logout(): void {
    this.closeMenu();
    this.auth.logout();
  }

  private syncKeywordFromUrl(url: string): void {
    const tree = this.router.parseUrl(url);
    const q = tree.queryParams['q'];
    const keyword = typeof q === 'string' ? q : '';
    if (keyword !== this.keyword.value) {
      this.keyword.setValue(keyword, { emitEvent: false });
    }
  }
}
