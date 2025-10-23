import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { MessageService } from './message.service';
import { Need } from '../models/needs';

@Injectable({ providedIn: 'root' })
export class NeedsService {
  // HttpClient via inject() keeps things tree-shakable and test-friendly
  private http = inject(HttpClient);

  /**
   * Base endpoint for Need resources.
   * TIP: move to environment.ts for dev/prod switching.
   */
  private needsUrl = 'http://localhost:8080/needs';

  /** Default JSON headers for POST/PUT/DELETE */
  private httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
  };

  constructor(private messageService: MessageService) {}

  // ---------------------------------------------------------------------------
  // Reads
  // ---------------------------------------------------------------------------

  /**
   * Fetch the full list of Needs.
   * Returns [] on error so the UI can continue rendering gracefully.
   */
  getNeeds(): Observable<Need[]> {
    return this.http.get<Need[]>(this.needsUrl).pipe(
      tap(() => this.log('fetched needs')),
      catchError(this.handleError<Need[]>('getNeeds', []))
    );
  }

  /**
   * Fetch a single Need by its canonical name.
   * @param name - the need's unique identifier (path segment-safe).
   * Returns `undefined` (typed as any) on error to avoid throwing.
   */
  getNeed(name: string): Observable<Need> {
    const url = `${this.needsUrl}/${encodeURIComponent(name)}`;
    return this.http.get<Need>(url).pipe(
      tap(() => this.log(`fetched need name=${name}`)),
      // NOTE: we intentionally pass `undefined as any` as the fallback
      // so downstream code can branch on truthiness without errors.
      catchError(this.handleError<Need>(`getNeed name=${name}`, undefined as any))
    );
  }

  // ---------------------------------------------------------------------------
  // Writes
  // ---------------------------------------------------------------------------

  /**
   * Update an existing Need (full or partial fields according to backend).
   * Uses PUT semantics (id inferred from body.name on the server).
   */
  updateNeed(need: Need): Observable<any> {
    return this.http.put(this.needsUrl, need, this.httpOptions).pipe(
      tap(() => this.log(`updated need name=${need.name}`)),
      catchError(this.handleError<any>('updateNeed'))
    );
  }

  /**
   * Create a new Need.
   * Returns the created entity from the server (including any defaults).
   */
  addNeed(need: Need): Observable<Need> {
    return this.http.post<Need>(this.needsUrl, need, this.httpOptions).pipe(
      tap((n: Need) => this.log(`added need name=${n.name}`)),
      catchError(this.handleError<Need>('addNeed'))
    );
  }

  /**
   * Delete a Need by name.
   * Uses a path parameter so the name must be unique and URL-safe.
   */
  deleteNeed(name: string): Observable<Need> {
    const url = `${this.needsUrl}/${encodeURIComponent(name)}`;
    return this.http.delete<Need>(url, this.httpOptions).pipe(
      tap(() => this.log(`deleted need name=${name}`)),
      catchError(this.handleError<Need>('deleteNeed'))
    );
  }

  /**
   * Search for needs by name.
   * IMPORTANT: server maps search to GET /needs/ (trailing slash),
   * and expects a query param `name`. We keep that quirk here.
   * Empty/whitespace-only terms return an empty array without calling the server.
   */
  searchNeeds(term: string): Observable<Need[]> {
    const trimmed = term?.trim();
    if (!trimmed) return of([]);

    const url = `${this.needsUrl}/?name=${encodeURIComponent(trimmed)}`;
    return this.http.get<Need[]>(url).pipe(
      tap(list =>
        list.length
          ? this.log(`found needs matching "${trimmed}"`)
          : this.log(`no needs matching "${trimmed}"`)
      ),
      catchError(this.handleError<Need[]>('searchNeeds', []))
    );
  }

  // ---------------------------------------------------------------------------
  // Error handling & logging
  // ---------------------------------------------------------------------------

  /**
   * Generic RxJS error handler.
   * - Logs the error to console and MessageService
   * - Returns a safe fallback observable so the app keeps running
   *
   * @param operation - label for the failed operation
   * @param result - optional fallback value to emit
   */
  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {
      // Dev visibility
      console.error(error);
      // User-friendly trace (can be wired to a toast/snackbar if desired)
      this.log(`${operation} failed: ${error?.message ?? error}`);
      // Keep the app running by returning a safe result
      return of(result as T);
    };
  }

  /** Surface Messages to a central service (e.g., for a message log panel). */
  private log(message: string) {
    this.messageService.add(`NeedsService: ${message}`);
  }
}
