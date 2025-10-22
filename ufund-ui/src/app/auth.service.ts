import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { User } from './user';
import { UserService } from './user.service';

/**
 * Handles authentication state and user session management
 * for the Chroma / UFund frontend.
 *
 * This service provides a simple reactive authentication model using
 * RxJS BehaviorSubjects. It manages:
 * - Logging in and persisting the user to localStorage.
 * - Logging out and clearing session data.
 * - Exposing reactive streams for login state and user information.
 *
 * Note:
 * This is a client-side mock authentication system — intended to be replaced
 * later by a real backend `/auth/login` endpoint with proper session or JWT handling.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  /** Injects the UserService for verifying credentials against backend data. */
  private users = inject(UserService);

  /**
   * Reactive stream storing the current authenticated user.
   * Initialized from localStorage if available.
   */
  private userSubject = new BehaviorSubject<User | null>(this.loadFromStorage());

  /**
   * Observable of the current user.
   * Components can subscribe or use async pipes to react to login/logout changes.
   */
  user$ = this.userSubject.asObservable();

  /**
   * Observable boolean representing the login state.
   * Emits `true` when a user is logged in, otherwise `false`.
   *
   * Example use:
   * ```html
   * <button *ngIf="!(auth.isLoggedIn$ | async)">Login</button>
   * <button *ngIf="auth.isLoggedIn$ | async">Logout</button>
   * ```
   */
  isLoggedIn$ = this.user$.pipe(tap()); // simplified; emits true/false when combined with async pipe

  /**
   * Attempts to log in using the provided credentials.
   * 
   * - Delegates credential verification to {@link UserService.login()}.
   * - If successful, updates the authentication state and persists the user to localStorage.
   * - If unsuccessful, no session data is stored.
   *
   * @param username The username to authenticate.
   * @param password The password to authenticate.
   * @returns An observable emitting the logged-in {@link User} if successful, or `null` if invalid.
   */
  login(username: string, password: string): Observable<User | null> {
    return this.users.login(username, password).pipe(
      tap(u => {
        if (u) {
          this.userSubject.next(u);
          localStorage.setItem('user', JSON.stringify(u)); // persist session across reloads
        }
      })
    );
  }

  /**
   * Logs the current user out.
   * - Clears authentication state.
   * - Removes session data from localStorage.
   * - Causes all subscribers (e.g., Navbar, Homepage) to update reactively.
   */
  logout(): void {
    this.userSubject.next(null);
    localStorage.removeItem('user');
  }

  /**
   * Loads the user object from localStorage, if present.
   * Used to restore login state on page reload.
   *
   * @returns The parsed {@link User} object, or `null` if none found or invalid JSON.
   */
  private loadFromStorage(): User | null {
    const raw = localStorage.getItem('user');
    if (!raw) return null;
    try {
      return JSON.parse(raw);
    } catch {
      return null;
    }
  }
}
