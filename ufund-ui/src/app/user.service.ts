// src/app/services/user.service.ts
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { User } from './user';

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/users'; // adjust if needed

  getUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.baseUrl}`);
  }

  getUser(id: string): Observable<User> {
    return this.http.get<User>(`${this.baseUrl}/${id}`);
  }

  searchUsers(q: string): Observable<User[]> {
    const params = new HttpParams().set('q', q);
    return this.http.get<User[]>(`${this.baseUrl}/search`, { params });
  }

  createUser(user: User): Observable<User> {
    return this.http.post<User>(`${this.baseUrl}`, user);
  }

  updateUser(id: string, user: User): Observable<User> {
    return this.http.put<User>(`${this.baseUrl}/${id}`, user);
  }

  deleteUser(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  /**
   * TEMP demo login (no real auth!):
   * - finds by username via /users/search?q=...
   * - compares password on client
   * Replace with a proper /auth/login endpoint later.
   */
  login(username: string, password: string): Observable<User | null> {
    return this.searchUsers(username).pipe(
      map(users => {
        const match = users.find(u => u.username === username);
        if (match && match.password === password) return match;
        return null;
      })
    );
  }
}
