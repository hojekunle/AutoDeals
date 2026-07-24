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

/** Any signed-in user (buyers, dealers, admins, reviewers). */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isAuthenticated()) {
    return true;
  }
  return loginTree(router, state.url);
};

export const authGuardChild: CanActivateChildFn = (route, state) =>
  authGuard(route, state);

export const authCanMatch: CanMatchFn = (_route, segments) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isAuthenticated()) {
    return true;
  }
  const returnUrl = '/' + segments.map((s) => s.path).join('/');
  return loginTree(router, returnUrl || '/portal');
};
