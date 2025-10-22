import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { User } from './user';

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/users';

  getUsers(): Observable<User[]> {
    return this.http.get<User[]>(this.baseUrl);
  }

  getUser(id: string): Observable<User> {
    return this.http.get<User>(`${this.baseUrl}/${id}`);
  }

  searchUsers(q: string): Observable<User[]> {
    const params = new HttpParams().set('q', q);
    return this.http.get<User[]>(`${this.baseUrl}/search`, { params });
  }

  createUser(user: User): Observable<User> {
    return this.http.post<User>(this.baseUrl, user);
  }

  updateUser(id: string, user: User): Observable<User> {
    return this.http.put<User>(`${this.baseUrl}/${id}`, user);
  }

  deleteUser(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  // TEMP demo login against users (replace with real /auth/login when you add it)
  login(username: string, password: string): Observable<User | null> {
    return this.searchUsers(username).pipe(
      map(users => {
        const u = users.find(x => x.username?.toLowerCase() === username.toLowerCase());
        return u && u.password === password ? u : null;
      })
    );
  }
}
