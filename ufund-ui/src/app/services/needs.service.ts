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

  getNeeds(): Observable<Need[]> {
    return this.http.get<Need[]>(this.needsUrl).pipe(
      tap(_ => this.log('fetched needs')),
      catchError(this.handleError<Need[]>('getNeeds', []))
    );
  }

  getNeed(name: string): Observable<Need> {
    const url = `${this.needsUrl}/${encodeURIComponent(name)}`;
    return this.http.get<Need>(url).pipe(
      tap(_ => this.log(`fetched need name=${name}`)),
      catchError(this.handleError<Need>(`getNeed name=${name}`, undefined as any))
    );
  }

  updateNeed(need: Need): Observable<any> {
    return this.http.put(this.needsUrl, need, this.httpOptions).pipe(
      tap(_ => this.log(`updated need name=${need.name}`)),
      catchError(this.handleError<any>('updateNeed'))
    );
  }

  addNeed(need: Need): Observable<Need> {
    return this.http.post<Need>(this.needsUrl, need, this.httpOptions).pipe(
      tap((n: Need) => this.log(`added need name=${n.name}`)),
      catchError(this.handleError<Need>('addNeed'))
    );
  }

  deleteNeed(name: string): Observable<Need> {
    const url = `${this.needsUrl}/${encodeURIComponent(name)}`;
    return this.http.delete<Need>(url, this.httpOptions).pipe(
      tap(_ => this.log(`deleted need name=${name}`)),
      catchError(this.handleError<Need>('deleteNeed'))
    );
  }

  /** IMPORTANT: server maps search to GET /needs/ (trailing slash) */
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

  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {
      console.error(error);
      this.log(`${operation} failed: ${error?.message ?? error}`);
      return of(result as T);
    };
  }

  private log(message: string) {
    this.messageService.add(`NeedsService: ${message}`);
  }
}
