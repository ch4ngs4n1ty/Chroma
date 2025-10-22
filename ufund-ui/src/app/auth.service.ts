import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { User } from './user'
import { UserService } from './user.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private users = inject(UserService);

  private userSubject = new BehaviorSubject<User | null>(this.loadFromStorage());
  user$ = this.userSubject.asObservable();
  isLoggedIn$ = this.user$.pipe(tap()); // for async pipe

  login(username: string, password: string): Observable<User | null> {
    return this.users.login(username, password).pipe(
      tap(u => {
        if (u) {
          this.userSubject.next(u);
          localStorage.setItem('user', JSON.stringify(u));
        }
      })
    );
  }

  logout(): void {
    this.userSubject.next(null);
    localStorage.removeItem('user');
  }

  private loadFromStorage(): User | null {
    const raw = localStorage.getItem('user');
    if (!raw) return null;
    try { return JSON.parse(raw); } catch { return null; }
  }
}
