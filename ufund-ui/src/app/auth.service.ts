import { Injectable, inject, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { BehaviorSubject, Observable, tap, map } from 'rxjs';
import { User } from './user';
import { UserService } from './user.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private users = inject(UserService);
  private platformId = inject(PLATFORM_ID);
  private isBrowser = isPlatformBrowser(this.platformId);

  // Initialize from storage only in the browser
  private userSubject = new BehaviorSubject<User | null>(
    this.isBrowser ? this.loadFromStorage() : null
  );

  user$ = this.userSubject.asObservable();

  // Make this actually boolean for templates
  isLoggedIn$ = this.user$.pipe(map(u => !!u));

  login(username: string, password: string): Observable<User | null> {
    return this.users.login(username, password).pipe(
      tap(u => {
        if (!u) return;
        this.userSubject.next(u);
        // Only touch localStorage in the browser
        if (this.isBrowser) {
          try { localStorage.setItem('user', JSON.stringify(u)); } catch {}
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
      return raw ? JSON.parse(raw) as User : null;
    } catch {
      return null;
    }
  }
}
