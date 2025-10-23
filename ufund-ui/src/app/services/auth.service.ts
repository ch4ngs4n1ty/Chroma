// src/app/auth.service.ts
import { Injectable, inject, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { BehaviorSubject, Observable, map, tap } from 'rxjs';
import { User } from '../models/user';
import { UserService } from './user.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private users = inject(UserService);
  private platformId = inject(PLATFORM_ID);
  private isBrowser = isPlatformBrowser(this.platformId);

  // keep the whole User from API so role/email/id are available across the app
  private userSubject = new BehaviorSubject<User | null>(
    this.isBrowser ? this.loadFromStorage() : null
  );

  user$ = this.userSubject.asObservable();
  isLoggedIn$ = this.user$.pipe(map(u => !!u));
  isManager$  = this.user$.pipe(map(u => (u?.role?.toLowerCase() === 'admin')));
  isHelper$   = this.user$.pipe(map(u => (!!u && u.role?.toLowerCase() !== 'admin')));

  /**
   * Use the API to authenticate. The backend returns a User (or null via our client logic).
   * We normalize role:
   *  - prefer user.role from API
   *  - fallback: username 'admin' -> role 'admin', otherwise 'user'
   */
  login(username: string, password: string): Observable<User | null> {
    return this.users.login(username, password).pipe(
      tap(u => {
        if (u) {
          const normalizedRole =
            (u.role?.toLowerCase() === 'admin' || u.username?.toLowerCase() === 'admin')
              ? 'admin'
              : 'user';
          const normalizedUser: User = { ...u, role: normalizedRole };

          this.userSubject.next(normalizedUser);
          if (this.isBrowser) {
            try { localStorage.setItem('user', JSON.stringify(normalizedUser)); } catch {}
          }
        }
      })
    );
  }

  logout(): void {
    this.userSubject.next(null);
    if (this.isBrowser) {
      try { localStorage.removeItem('user'); } catch {}
    }
  }

  private loadFromStorage(): User | null {
    try {
      const raw = localStorage.getItem('user');
      return raw ? (JSON.parse(raw) as User) : null;
    } catch {
      return null;
    }
  }
}
