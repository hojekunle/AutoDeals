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

/** Admin-only area. */
export const adminGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) {
    return loginTree(router, state.url);
  }
  if (auth.isAdmin()) {
    return true;
  }
  return router.createUrlTree(['/']);
};

export const adminGuardChild: CanActivateChildFn = (route, state) =>
  adminGuard(route, state);

export const adminCanMatch: CanMatchFn = (_route, segments) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) {
    const returnUrl = '/' + segments.map((s) => s.path).join('/');
    return loginTree(router, returnUrl || '/admin');
  }
  return auth.isAdmin() ? true : router.createUrlTree(['/']);
};
