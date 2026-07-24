import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const portalHomeGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return router.parseUrl(auth.portalHomeUrl());
};

export const sellerPortalGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) {
    return router.createUrlTree(['/auth/login'], { queryParams: { returnUrl: '/portal/listings' } });
  }
  return auth.isSeller() ? true : router.parseUrl(auth.portalHomeUrl());
};

export const buyerPortalGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) {
    return router.createUrlTree(['/auth/login'], { queryParams: { returnUrl: '/portal/watches' } });
  }
  return auth.isBuyerPortal() ? true : router.parseUrl(auth.portalHomeUrl());
};
