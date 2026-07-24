import { RenderMode, ServerRoute } from '@angular/ssr';

/**
 * Auth-gated areas render on the client so guards can read the session from
 * localStorage. Public browse pages stay server-rendered.
 */
export const serverRoutes: ServerRoute[] = [
  { path: 'auth/login', renderMode: RenderMode.Client },
  { path: 'auth/register', renderMode: RenderMode.Client },
  { path: 'admin', renderMode: RenderMode.Client },
  { path: 'admin/**', renderMode: RenderMode.Client },
  { path: 'portal', renderMode: RenderMode.Client },
  { path: 'portal/**', renderMode: RenderMode.Client },
  { path: 'review', renderMode: RenderMode.Client },
  { path: 'checkout', renderMode: RenderMode.Client },
  { path: 'orders', renderMode: RenderMode.Client },
  { path: 'orders/**', renderMode: RenderMode.Client },
  { path: 'search', renderMode: RenderMode.Server },
  { path: 'vehicles/:id', renderMode: RenderMode.Server },
  { path: 'auctions/:id', renderMode: RenderMode.Server },
  { path: 'cart', renderMode: RenderMode.Server },
  { path: '**', renderMode: RenderMode.Server },
];
