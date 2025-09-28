import { Injectable } from '@angular/core';
import { Subscription } from './subscriptions';
import { Observable, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { MessageService } from './message.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class SubscriptionService {
  private subscriptionsUrl = 'http://localhost:8080/subscriptions';

  httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
  };

  constructor(private messageService: MessageService, private http: HttpClient) {}

  getSubscriptions(): Observable<Subscription[]> {
    return this.http.get<Subscription[]>(this.subscriptionsUrl).pipe(
      tap(_ => this.log('fetched subscriptions')),
      catchError(this.handleError<Subscription[]>('getSubscriptions', []))
    );
  }

  getSubscription(id: string): Observable<Subscription> {
    const url = `${this.subscriptionsUrl}/${id}`;
    return this.http.get<Subscription>(url).pipe(
      tap(_ => this.log(`fetched subscription id=${id}`)),
      catchError(this.handleError<Subscription>(`getSubscription id=${id}` as any))
    );
  }

  updateSubscription(subscription: Subscription): Observable<any> {
    return this.http.put(this.subscriptionsUrl, subscription, this.httpOptions).pipe(
      tap(_ => this.log(`updated subscription id=${subscription.id}`)),
      catchError(this.handleError<any>('updateSubscription'))
    );
  }

  addSubscription(subscription: Subscription): Observable<Subscription> {
    return this.http.post<Subscription>(this.subscriptionsUrl, subscription, this.httpOptions).pipe(
      tap((s: Subscription) => this.log(`added subscription w/ id=${s.id}`)),
      catchError(this.handleError<Subscription>('addSubscription'))
    );
  }

  deleteSubscription(id: string): Observable<Subscription> {
    const url = `${this.subscriptionsUrl}/${id}`;
    return this.http.delete<Subscription>(url, this.httpOptions).pipe(
      tap(_ => this.log(`deleted subscription id=${id}`)),
      catchError(this.handleError<Subscription>('deleteSubscription'))
    );
  }

  searchSubscriptions(term: string): Observable<Subscription[]> {
    if (!term.trim()) return of([]);
    return this.http.get<Subscription[]>(
      `${this.subscriptionsUrl}?name=${encodeURIComponent(term)}`
    ).pipe(
      tap(x => x.length
        ? this.log(`found subscriptions matching "${term}"`)
        : this.log(`no subscriptions matching "${term}"`)),
      catchError(this.handleError<Subscription[]>('searchSubscriptions', []))
    );
  }


  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {
      console.error(error);
      this.log(`${operation} failed: ${error.message}`);
      return of(result as T);
    };
  }

  private log(message: string) {
    this.messageService.add(`SubscriptionService: ${message}`);
  }
}
