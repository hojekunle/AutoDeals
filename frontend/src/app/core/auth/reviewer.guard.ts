import { inject } from '@angular/core';
import {
  CanActivateChildFn,
  CanActivateFn,
  CanMatchFn,
  Router,
  UrlTree,
} from '@angular/router';
import { AuthService } from './auth.service';

function loginTree(router: Router, returnUrl?: string): UrlTree {
  return router.createUrlTree(['/auth/login'], {
    queryParams: returnUrl && returnUrl !== '/' ? { returnUrl } : undefined,
  });
}

/** Reviewer queue — REVIEWER or ADMIN. */
export const reviewerGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) {
    return loginTree(router, state.url);
  }
  if (auth.hasRole('REVIEWER') || auth.hasRole('ADMIN')) {
    return true;
  }
  return router.createUrlTree(['/']);
};

export const reviewerGuardChild: CanActivateChildFn = (route, state) =>
  reviewerGuard(route, state);

export const reviewerCanMatch: CanMatchFn = (_route, segments) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) {
    const returnUrl = '/' + segments.map((s) => s.path).join('/');
    return loginTree(router, returnUrl || '/review');
  }
  return auth.hasRole('REVIEWER') || auth.hasRole('ADMIN')
    ? true
    : router.createUrlTree(['/']);
};
