import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { MessageService } from './message.service';

// If you already have a Need model file, import it instead of redefining here.
export interface Need {
  id: string;                 // e.g., "need-001"
  name: string;               // e.g., "4G/5G Hotspot"
  type: string;               // e.g., "hardware" | "service"
  cost_usd: number;           // e.g., 79.99
  quantity: number;           // e.g., 15
  subscription_id?: string;   // optional: link to a subscription (e.g., "sub-200")
}

@Injectable({ providedIn: 'root' })
export class NeedsService {
  // Match your backend controller path
  private needsUrl = 'http://localhost:8080/needs';

  httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
  };

  constructor(private http: HttpClient, private messageService: MessageService) {}

  /** GET: all needs */
  getNeeds(): Observable<Need[]> {
    return this.http.get<Need[]>(this.needsUrl).pipe(
      tap(_ => this.log('fetched needs')),
      catchError(this.handleError<Need[]>('getNeeds', []))
    );
  }

  /** GET: single need by id */
  getNeed(id: string): Observable<Need> {
    const url = `${this.needsUrl}/${id}`;
    return this.http.get<Need>(url).pipe(
      tap(_ => this.log(`fetched need id=${id}`)),
      catchError(this.handleError<Need>(`getNeed id=${id}` as any))
    );
  }

  /** PUT: update a need */
  updateNeed(need: Need): Observable<any> {
    return this.http.put(this.needsUrl, need, this.httpOptions).pipe(
      tap(_ => this.log(`updated need id=${need.id}`)),
      catchError(this.handleError<any>('updateNeed'))
    );
  }

  /** POST: create a new need */
  addNeed(need: Need): Observable<Need> {
    return this.http.post<Need>(this.needsUrl, need, this.httpOptions).pipe(
      tap((n: Need) => this.log(`added need w/ id=${n.id}`)),
      catchError(this.handleError<Need>('addNeed'))
    );
  }

  /** DELETE: remove a need by id */
  deleteNeed(id: string): Observable<Need> {
    const url = `${this.needsUrl}/${id}`;
    return this.http.delete<Need>(url, this.httpOptions).pipe(
      tap(_ => this.log(`deleted need id=${id}`)),
      catchError(this.handleError<Need>('deleteNeed'))
    );
  }

  /** GET: search needs by name (e.g., /needs?name=hotspot) */
  searchNeeds(term: string): Observable<Need[]> {
    if (!term.trim()) return of([]);
    return this.http.get<Need[]>(
      `${this.needsUrl}?name=${encodeURIComponent(term)}`
    ).pipe(
      tap(list => list.length
        ? this.log(`found needs matching "${term}"`)
        : this.log(`no needs matching "${term}"`)),
      catchError(this.handleError<Need[]>('searchNeeds', []))
    );
  }

  /** Shared error handler (same pattern as SubscriptionService) */
  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {
      console.error(error);
      this.log(`${operation} failed: ${error.message}`);
      return of(result as T);
    };
  }

  private log(message: string) {
    this.messageService.add(`NeedsService: ${message}`);
  }
}
