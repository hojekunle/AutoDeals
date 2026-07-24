import { Component, computed, inject, input } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { filter, map, startWith } from 'rxjs';

export interface BreadcrumbItem {
  label: string;
  url: string | null;
}

const SEGMENT_LABELS: Record<string, string> = {
  search: 'Buy',
  vehicles: 'Vehicles',
  auctions: 'Auctions',
  cart: 'Cart',
  checkout: 'Checkout',
  orders: 'Orders',
  terms: 'Terms & fees',
  auth: 'Account',
  login: 'Sign in',
  register: 'Register',
  portal: 'Portal',
  listings: 'Listings',
  bids: 'My bids',
  admin: 'Admin',
  users: 'Users',
  reports: 'Sales report',
  disputes: 'Disputes',
  fees: 'Fees',
  finance: 'Finance',
  review: 'Review',
};

@Component({
  selector: 'app-breadcrumbs',
  standalone: true,
  imports: [RouterLink, MatIconModule],
  templateUrl: './breadcrumbs.html',
  styleUrl: './breadcrumbs.scss',
  host: {
    '[class.light]': 'tone() === "light"',
    '[class.dark]': 'tone() === "dark"',
    '[hidden]': '!visible()',
  },
})
export class BreadcrumbsComponent {
  private readonly router = inject(Router);

  /** Light = on dark header; dark = on light page backgrounds. */
  readonly tone = input<'light' | 'dark'>('dark');

  private readonly url = toSignal(
    this.router.events.pipe(
      filter((e): e is NavigationEnd => e instanceof NavigationEnd),
      map((e) => e.urlAfterRedirects.split('?')[0] || '/'),
      startWith(this.router.url.split('?')[0] || '/')
    ),
    { initialValue: this.router.url.split('?')[0] || '/' }
  );

  readonly crumbs = computed(() => this.buildCrumbs(this.url()));
  readonly visible = computed(() => this.crumbs().length > 1);

  private buildCrumbs(rawUrl: string): BreadcrumbItem[] {
    const path = (rawUrl.split('?')[0] || '/').replace(/\/+$/, '') || '/';
    if (path === '/') {
      return [{ label: 'Home', url: null }];
    }

    const segments = path.split('/').filter(Boolean);
    const crumbs: BreadcrumbItem[] = [{ label: 'Home', url: '/' }];
    let acc = '';

    segments.forEach((segment, index) => {
      acc += `/${segment}`;
      const isLast = index === segments.length - 1;
      crumbs.push({
        label: this.labelFor(segment, segments[index - 1]),
        url: isLast ? null : acc,
      });
    });

    return crumbs;
  }

  private labelFor(segment: string, parent?: string): string {
    if (SEGMENT_LABELS[segment]) {
      return SEGMENT_LABELS[segment];
    }
    if (this.looksLikeId(segment)) {
      if (parent === 'vehicles') return 'Vehicle';
      if (parent === 'auctions') return 'Auction room';
      if (parent === 'orders') return 'Receipt';
      return 'Details';
    }
    return segment
      .split('-')
      .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
      .join(' ');
  }

  private looksLikeId(segment: string): boolean {
    return (
      /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(segment) ||
      /^[0-9a-f]{24,}$/i.test(segment) ||
      /^\d+$/.test(segment) ||
      (segment.length > 18 && /[0-9]/.test(segment) && !SEGMENT_LABELS[segment])
    );
  }
}
