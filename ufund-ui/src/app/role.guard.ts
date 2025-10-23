import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService, Role } from './services/auth.service';
import { map } from 'rxjs/operators';

/**
 * Route Guard that restricts access based on user authentication and role.
 *
 * This guard works with Angular’s standalone route configuration (v15+).
 * It checks:
 *  - If the user is not logged in → redirects to `/login`
 *  - If the route requires a specific role → checks the logged-in user's role
 *  - If the role does not match → redirects to `/`
 *
 * Example usage in route definitions:
 * ```ts
 * {
 *   path: 'manage',
 *   canActivate: [roleGuard],
 *   data: { role: 'admin' }
 * }
 * ```
 */
export const roleGuard: CanActivateFn = (route) => {
  // Inject dependencies (Angular v15+ standalone injection style)
  const auth = inject(AuthService);
  const router = inject(Router);

  // Read the required role (if any) from the route's data
  const required = route.data?.['role'] as Role | undefined;

  // Return an observable that emits true/false based on authorization
  return auth.user$.pipe(
    map(user => {
      // Case 1: No user logged in → redirect to login page
      if (!user) {
        router.navigate(['/login']);
        return false;
      }

      // Case 2: User logged in, but route requires a specific role (e.g., 'admin')
      if (required && user.role !== required) {
        router.navigate(['/']);
        return false;
      }

      // Case 3: User logged in and authorized → allow access
      return true;
    })
  );
};
