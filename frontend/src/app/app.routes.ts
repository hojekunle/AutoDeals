import { Routes } from '@angular/router';
import { adminCanMatch, adminGuard, adminGuardChild } from './core/auth/admin.guard';
import { authCanMatch, authGuard, authGuardChild } from './core/auth/auth.guard';
import { guestGuard } from './core/auth/guest.guard';
import { buyerPortalGuard, portalHomeGuard, sellerPortalGuard } from './core/auth/portal.guard';
import { reviewerCanMatch, reviewerGuard } from './core/auth/reviewer.guard';

export const routes: Routes = [
  {
    path: 'auth/login',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login/login').then((m) => m.LoginComponent),
  },
  {
    path: 'auth/register',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/register/register').then((m) => m.RegisterComponent),
  },
  {
    path: 'review',
    canMatch: [reviewerCanMatch],
    canActivate: [reviewerGuard],
    loadComponent: () =>
      import('./features/review/reviewer-queue').then((m) => m.ReviewerQueueComponent),
  },
  {
    path: 'admin',
    canMatch: [adminCanMatch],
    canActivate: [adminGuard],
    canActivateChild: [adminGuardChild],
    loadComponent: () =>
      import('./layout/admin-layout/admin-layout').then((m) => m.AdminLayoutComponent),
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/admin/dashboard/admin-dashboard').then((m) => m.AdminDashboardComponent),
      },
      {
        path: 'users',
        loadComponent: () =>
          import('./features/admin/users/admin-users').then((m) => m.AdminUsersComponent),
      },
      {
        path: 'reports',
        loadComponent: () =>
          import('./features/admin/reports/admin-reports').then((m) => m.AdminReportsComponent),
      },
      {
        path: 'listings',
        loadComponent: () =>
          import('./features/admin/listings/admin-listings').then((m) => m.AdminListingsComponent),
      },
      {
        path: 'disputes',
        loadComponent: () =>
          import('./features/admin/disputes/admin-disputes').then((m) => m.AdminDisputesComponent),
      },
      {
        path: 'fees',
        loadComponent: () =>
          import('./features/admin/fees/admin-fees').then((m) => m.AdminFeesComponent),
      },
      {
        path: 'finance',
        loadComponent: () =>
          import('./features/admin/finance/admin-finance').then((m) => m.AdminFinanceComponent),
      },
      {
        path: 'auctions',
        loadComponent: () =>
          import('./features/admin/auctions/admin-auctions').then((m) => m.AdminAuctionsComponent),
      },
    ],
  },
  {
    path: 'portal',
    canMatch: [authCanMatch],
    canActivate: [authGuard],
    canActivateChild: [authGuardChild],
    loadComponent: () =>
      import('./layout/portal-layout/portal-layout').then((m) => m.PortalLayoutComponent),
    children: [
      {
        path: '',
        pathMatch: 'full',
        canActivate: [portalHomeGuard],
        children: [],
      },
      {
        path: 'listings',
        canActivate: [sellerPortalGuard],
        loadComponent: () =>
          import('./features/portal/listings/portal-listings').then((m) => m.PortalListingsComponent),
      },
      {
        path: 'listings/new',
        canActivate: [sellerPortalGuard],
        loadComponent: () =>
          import('./features/portal/listing-form/portal-listing-form').then(
            (m) => m.PortalListingFormComponent
          ),
      },
      {
        path: 'listings/:id/edit',
        canActivate: [sellerPortalGuard],
        loadComponent: () =>
          import('./features/portal/listing-form/portal-listing-form').then(
            (m) => m.PortalListingFormComponent
          ),
      },
      {
        path: 'watches',
        canActivate: [buyerPortalGuard],
        loadComponent: () =>
          import('./features/portal/watches/portal-watches').then((m) => m.PortalWatchesComponent),
      },
      {
        path: 'auctions',
        canActivate: [buyerPortalGuard],
        loadComponent: () =>
          import('./features/portal/auctions/portal-auctions').then((m) => m.PortalAuctionsComponent),
      },
      {
        path: 'orders',
        canActivate: [buyerPortalGuard],
        loadComponent: () =>
          import('./features/portal/orders/portal-orders').then((m) => m.PortalOrdersComponent),
      },
    ],
  },
  {
    path: '',
    loadComponent: () =>
      import('./layout/main-layout/main-layout').then((m) => m.MainLayoutComponent),
    children: [
      {
        path: '',
        loadComponent: () => import('./features/home/home').then((m) => m.HomeComponent),
      },
      {
        path: 'search',
        loadComponent: () => import('./features/search/search').then((m) => m.SearchComponent),
      },
      {
        path: 'vehicles/:id',
        loadComponent: () =>
          import('./features/vehicle-detail/vehicle-detail').then((m) => m.VehicleDetailComponent),
      },
      {
        path: 'auctions',
        loadComponent: () =>
          import('./features/auctions/auction-list/auction-list').then(
            (m) => m.AuctionListComponent
          ),
      },
      {
        path: 'auctions/:id',
        loadComponent: () =>
          import('./features/auctions/auction-room/auction-room').then(
            (m) => m.AuctionRoomComponent
          ),
      },
      {
        path: 'cart',
        loadComponent: () => import('./features/cart/cart').then((m) => m.CartComponent),
      },
      {
        path: 'checkout',
        canMatch: [authCanMatch],
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/checkout/checkout').then((m) => m.CheckoutComponent),
      },
      {
        path: 'orders',
        canMatch: [authCanMatch],
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/orders/order-list/order-list').then((m) => m.OrderListComponent),
      },
      {
        path: 'orders/:id',
        canMatch: [authCanMatch],
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/orders/order-receipt/order-receipt').then(
            (m) => m.OrderReceiptComponent
          ),
      },
      {
        path: 'terms',
        loadComponent: () => import('./features/legal/terms/terms').then((m) => m.TermsComponent),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
