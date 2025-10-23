import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { MessageService } from './message.service';
import { Need } from '../models/needs';

@Injectable({ providedIn: 'root' })
export class NeedsService {
  private http = inject(HttpClient);
  private needsUrl = 'http://localhost:8080/needs';

  private httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
  };

  constructor(private messageService: MessageService) {}

  /** GET: fetch all needs */
  getNeeds(): Observable<Need[]> {
    return this.http.get<Need[]>(this.needsUrl).pipe(
      tap(_ => this.log('fetched needs')),
      catchError(this.handleError<Need[]>('getNeeds', []))
    );
  }

  /** GET: fetch a single need by name */
  getNeed(name: string): Observable<Need> {
    const url = `${this.needsUrl}/${encodeURIComponent(name)}`;
    return this.http.get<Need>(url).pipe(
      tap(_ => this.log(`fetched need name=${name}`)),
      catchError(this.handleError<Need>(`getNeed name=${name}` as any))
    );
  }

  /** PUT: update an existing need */
  updateNeed(need: Need): Observable<any> {
    return this.http.put(this.needsUrl, need, this.httpOptions).pipe(
      tap(_ => this.log(`updated need name=${need.name}`)),
      catchError(this.handleError<any>('updateNeed'))
    );
  }

  /** ADD: add a need to the cart */
  addToCart(need: Need): Observable<any> {
    const url = `${this.needsUrl}/${encodeURIComponent(need.name)}/cart`;
    return this.http.post(url, {}, this.httpOptions).pipe(
      tap(_ => this.log(`added need to cart name=${need.name}`)),
      catchError(this.handleError<any>('addToCart'))
    );
  }

  /** POST: create a new need */
  addNeed(need: Need): Observable<Need> {
    return this.http.post<Need>(this.needsUrl, need, this.httpOptions).pipe(
      tap((n: Need) => this.log(`added need name=${n.name}`)),
      catchError(this.handleError<Need>('addNeed'))
    );
  }

  /** DELETE: remove a need by name */
  deleteNeed(name: string): Observable<Need> {
    const url = `${this.needsUrl}/${encodeURIComponent(name)}`;
    return this.http.delete<Need>(url, this.httpOptions).pipe(
      tap(_ => this.log(`deleted need name=${name}`)),
      catchError(this.handleError<Need>('deleteNeed'))
    );
  }

  /** GET: search needs by substring of name */
  searchNeeds(term: string): Observable<Need[]> {
    if (!term.trim()) return of([]);
    const url = `${this.needsUrl}?name=${encodeURIComponent(term)}`;
    return this.http.get<Need[]>(url).pipe(
      tap(list =>
        list.length
          ? this.log(`found needs matching "${term}"`)
          : this.log(`no needs matching "${term}"`)
      ),
      catchError(this.handleError<Need[]>('searchNeeds', []))
    );
  }

  /** Shared error handler */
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
