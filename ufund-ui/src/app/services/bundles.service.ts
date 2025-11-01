import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { MessageService } from './message.service';
import { Bundle } from '../models/bundle';

@Injectable({ providedIn: 'root' })
export class BundlesService {
  private http = inject(HttpClient);

  // Base endpoint for Bundle resources
  private bundlesUrl = 'http://localhost:8080/bundles';

  private httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
  };

  constructor(private messages: MessageService) {}

  // Reads --------------------------------------------------------------------

  getBundles(): Observable<Bundle[]> {
    return this.http.get<Bundle[]>(this.bundlesUrl).pipe(
      tap(() => this.log('fetched bundles')),
      catchError(this.handleError<Bundle[]>('getBundles', []))
    );
  }

  getBundle(id: string): Observable<Bundle> {
    const url = `${this.bundlesUrl}/${encodeURIComponent(id)}`;
    return this.http.get<Bundle>(url).pipe(
      tap(() => this.log(`fetched bundle id=${id}`)),
      catchError(this.handleError<Bundle>(`getBundle id=${id}`, undefined as any))
    );
  }

  // Writes -------------------------------------------------------------------

  addBundle(bundle: Bundle): Observable<Bundle> {
    return this.http.post<Bundle>(this.bundlesUrl, bundle, this.httpOptions).pipe(
      tap((b) => this.log(`added bundle id=${b.id}`)),
      catchError(this.handleError<Bundle>('addBundle'))
    );
  }

  updateBundle(bundle: Bundle): Observable<any> {
    return this.http.put(this.bundlesUrl, bundle, this.httpOptions).pipe(
      tap(() => this.log(`updated bundle id=${bundle.id}`)),
      catchError(this.handleError<any>('updateBundle'))
    );
  }

  deleteBundle(id: string): Observable<Bundle> {
    const url = `${this.bundlesUrl}/${encodeURIComponent(id)}`;
    return this.http.delete<Bundle>(url, this.httpOptions).pipe(
      tap(() => this.log(`deleted bundle id=${id}`)),
      catchError(this.handleError<Bundle>('deleteBundle'))
    );
  }

  searchBundles(term: string): Observable<Bundle[]> {
    const trimmed = term?.trim();
    if (!trimmed) return of([]);
    const url = `${this.bundlesUrl}?name=${encodeURIComponent(trimmed)}`;
    return this.http.get<Bundle[]>(url).pipe(
      tap(list => list.length
        ? this.log(`found bundles matching "${trimmed}"`)
        : this.log(`no bundles matching "${trimmed}"`)
      ),
      catchError(this.handleError<Bundle[]>('searchBundles', []))
    );
  }

  // Helpers ------------------------------------------------------------------

  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {
      console.error(error);
      this.log(`${operation} failed: ${error?.message ?? error}`);
      return of(result as T);
    };
  }

  private log(msg: string) {
    this.messages.add(`BundlesService: ${msg}`);
  }
}

