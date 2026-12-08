import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../environments/environment';

/**
 * Prepends the configured backend origin to relative `/api` calls when the
 * frontend and backend are deployed on separate origins.
 */
export const apiBaseUrlInterceptor: HttpInterceptorFn = (request, next) => {
  const baseUrl = environment.apiBaseUrl;
  if (baseUrl && request.url.startsWith('/api')) {
    return next(request.clone({ url: `${baseUrl}${request.url}` }));
  }
  return next(request);
};
