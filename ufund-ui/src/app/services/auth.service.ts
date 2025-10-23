import { Injectable, inject, PLATFORM_ID, OnDestroy } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { BehaviorSubject, Observable, Subscription, fromEvent, map, tap } from 'rxjs';
import { User } from '../models/user';
import { UserService } from './user.service';

export type Role = 'admin' | 'user';

const STORAGE_KEY = 'user';

@Injectable({ providedIn: 'root' })
export class AuthService implements OnDestroy {
  private users = inject(UserService);
  private platformId = inject(PLATFORM_ID);
  private isBrowser = isPlatformBrowser(this.platformId);

  private storageSub?: Subscription;

  // Keep the whole User from API so role/email/id are available across the app
  private userSubject = new BehaviorSubject<User | null>(
    this.isBrowser ? this.loadFromStorage() : null
  );

  /** Public streams */
  user$ = this.userSubject.asObservable();
  isLoggedIn$ = this.user$.pipe(map(u => !!u));
  isManager$  = this.user$.pipe(map(u => u?.role?.toLowerCase() === 'admin'));
  isHelper$   = this.user$.pipe(map(u => !!u && u.role?.toLowerCase() !== 'admin'));

  constructor() {
    // Cross-tab sync: listen to storage changes and update local state
    if (this.isBrowser) {
      this.storageSub = fromEvent<StorageEvent>(window, 'storage').subscribe(ev => {
        if (ev.key === STORAGE_KEY) {
          this.userSubject.next(this.loadFromStorage());
        }
      });
    }
  }

  /**
   * Use the API to authenticate. Normalize role and ensure we have an id.
   */
  login(username: string, password: string): Observable<User | null> {
    return this.users.login(username, password).pipe(
      tap(u => {
        if (!u) return;

        // Normalize role
        const normalizedRole: Role =
          (u.role?.toLowerCase() === 'admin' || u.username?.toLowerCase() === 'admin')
            ? 'admin'
            : 'user';

        // Ensure we have an id (backends sometimes return only username)
        const id = (u as any).id ?? u.username;

        const normalizedUser: User = { ...u, id, role: normalizedRole };

        this.userSubject.next(normalizedUser);
        if (this.isBrowser) {
          try { localStorage.setItem(STORAGE_KEY, JSON.stringify(normalizedUser)); } catch {}
        }
      })
    );
  }

  logout(): void {
    this.userSubject.next(null);
    if (this.isBrowser) {
      try { localStorage.removeItem(STORAGE_KEY); } catch {}
    }
    // Optionally navigate to /login here if you want
    // this.router.navigate(['/login']);
  }

  /** Synchronous getters (handy in guards/components) */
  get currentUser(): User | null {
    return this.userSubject.value;
  }
  get currentUserId(): string | null {
    return this.userSubject.value?.id ?? this.userSubject.value?.username ?? null;
  }
  get currentRole(): Role | null {
    return (this.userSubject.value?.role?.toLowerCase() as Role) ?? null;
  }

  private loadFromStorage(): User | null {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return null;
      const u = JSON.parse(raw) as User;
      // Re-ensure id on hydration
      (u as any).id = (u as any).id ?? u.username;
      return u;
    } catch {
      return null;
    }
  }

  ngOnDestroy(): void {
    this.storageSub?.unsubscribe();
  }
}
