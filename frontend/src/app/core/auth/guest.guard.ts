import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/** Blocks the login/register pages when already signed in. */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) {
    return true;
  }
  if (auth.isAdmin()) {
    return router.createUrlTree(['/admin']);
  }
  if (auth.hasRole('REVIEWER')) {
    return router.createUrlTree(['/review']);
  }
  return router.createUrlTree(['/portal']);
};
