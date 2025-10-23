import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { User } from '../models/user';

/**
 * Service for interacting with the backend User API.
 * 
 * Provides CRUD operations (create, read, update, delete) and a
 * temporary login mechanism used before a dedicated authentication
 * endpoint is implemented.
 * 
 * Base API URL: `http://localhost:8080/users`
 */
@Injectable({ providedIn: 'root' })
export class UserService {
  /** Injects Angular's HttpClient for REST communication. */
  private http = inject(HttpClient);

  /** Base URL for the user endpoint on the backend API. */
  private baseUrl = 'http://localhost:8080/users';

  /**
   * Retrieves all users from the backend.
   *
   * @returns An observable that emits an array of {@link User} objects.
   */
  getUsers(): Observable<User[]> {
    return this.http.get<User[]>(this.baseUrl);
  }

  /**
   * Retrieves a single user by ID.
   *
   * @param id The unique ID of the user (e.g., `"user-101"`).
   * @returns An observable that emits the requested {@link User}.
   */
  getUser(id: string): Observable<User> {
    return this.http.get<User>(`${this.baseUrl}/${id}`);
  }

  /**
   * Searches for users by a query string.
   * 
   * The backend performs a case-insensitive match against usernames or emails.
   *
   * @param q The search query text.
   * @returns An observable that emits all matching {@link User} objects.
   */
  searchUsers(q: string): Observable<User[]> {
    const params = new HttpParams().set('q', q);
    return this.http.get<User[]>(`${this.baseUrl}/search`, { params });
  }

  /**
   * Creates a new user by sending a POST request to the backend.
   * 
   * The backend validates uniqueness of username/email and assigns a new ID.
   *
   * @param user The {@link User} object to create.
   * @returns An observable that emits the newly created user.
   */
  createUser(user: User): Observable<User> {
    return this.http.post<User>(this.baseUrl, user);
  }

  /**
   * Updates an existing user record.
   * 
   * Typically used for modifying user profiles or roles.
   *
   * @param id   The ID of the user to update.
   * @param user The updated {@link User} object.
   * @returns An observable that emits the updated user data.
   */
  updateUser(id: string, user: User): Observable<User> {
    return this.http.put<User>(`${this.baseUrl}/${id}`, user);
  }

  /**
   * Deletes a user by ID.
   *
   * @param id The user’s unique identifier.
   * @returns An observable that completes when the deletion succeeds.
   */
  deleteUser(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  /**
   * TEMPORARY: Client-side login simulation.
   * 
   * This method mimics an authentication process by:
   *  - Fetching all users matching the given username.
   *  - Checking the first user whose password matches exactly.
   * 
   * Once a real authentication endpoint is added (e.g., `/auth/login`),
   * this should be replaced with proper token-based login.
   *
   * @param username The entered username.
   * @param password The entered password.
   * @returns An observable that emits the matching {@link User} if credentials are valid,
   *          or `null` if login fails.
   */
  login(username: string, password: string): Observable<User | null> {
    return this.searchUsers(username).pipe(
      map(users => {
        const u = users.find(x => x.username?.toLowerCase() === username.toLowerCase());
        return u && u.password === password ? u : null;
      })
    );
  }
}
