import { HttpInterceptorFn } from '@angular/common/http';

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  if (req.url.includes('/api/') || req.url.endsWith('/api')) {
    return next(
      req.clone({
        setHeaders: {
          Accept: 'application/json',
          'X-Requested-With': 'XMLHttpRequest',
        },
      })
    );
  }
  return next(req);
};
