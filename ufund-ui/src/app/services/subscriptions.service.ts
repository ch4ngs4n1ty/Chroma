import { Injectable, inject } from '@angular/core';
import { Subscription } from '../models/subscriptions';
import { Observable, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { MessageService } from './message.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class SubscriptionService {
  // Base URL of the subscriptions API (your backend)
  private subscriptionsUrl = 'http://localhost:8080/subscriptions';

  // Inject dependencies
  private messageService = inject(MessageService);
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  // Helper method to get HTTP options with user ID header for authorization
  private getHttpOptions(): { headers: HttpHeaders } {
    const headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    const userId = this.auth.currentUserId;

    if (userId) {
      return { headers: headers.set('X-User-Id', userId) };
    }
    return { headers };
  }

  // Fetch all subscriptions
  getSubscriptions(): Observable<Subscription[]> {
    return this.http.get<Subscription[]>(this.subscriptionsUrl).pipe(
      tap(_ => this.log('fetched subscriptions')), // log success
      catchError(this.handleError<Subscription[]>('getSubscriptions', [])) // log + return empty list if error
    );
  }

  // Fetch a single subscription by ID
  getSubscription(id: string): Observable<Subscription> {
    const url = `${this.subscriptionsUrl}/${id}`;
    return this.http.get<Subscription>(url).pipe(
      tap(_ => this.log(`fetched subscription id=${id}`)),
      catchError(this.handleError<Subscription>(`getSubscription id=${id}` as any))
    );
  }

  // Update a subscription (PUT request)
  // Requires admin role - sends X-User-Id header for backend authorization
  updateSubscription(subscription: Subscription): Observable<any> {
    return this.http.put(this.subscriptionsUrl, subscription, this.getHttpOptions()).pipe(
      tap(_ => this.log(`updated subscription id=${subscription.id}`)),
      catchError(this.handleError<any>('updateSubscription'))
    );
  }

  // Add a new subscription (POST request)
  // Requires admin role - sends X-User-Id header for backend authorization
  addSubscription(subscription: Subscription): Observable<Subscription> {
    return this.http.post<Subscription>(this.subscriptionsUrl, subscription, this.getHttpOptions()).pipe(
      tap((s: Subscription) => this.log(`added subscription w/ id=${s.id}`)),
      catchError(this.handleError<Subscription>('addSubscription'))
    );
  }

  // Delete a subscription by ID
  // Requires admin role - sends X-User-Id header for backend authorization
  deleteSubscription(id: string): Observable<Subscription> {
    const url = `${this.subscriptionsUrl}/${id}`;
    return this.http.delete<Subscription>(url, this.getHttpOptions()).pipe(
      tap(_ => this.log(`deleted subscription id=${id}`)),
      catchError(this.handleError<Subscription>('deleteSubscription'))
    );
  }

  // Search for subscriptions by name
  searchSubscriptions(term: string): Observable<Subscription[]> {
    if (!term.trim()) return of([]); // return empty if no search term
    return this.http.get<Subscription[]>(
      `${this.subscriptionsUrl}?name=${encodeURIComponent(term)}`
    ).pipe(
      tap(x => x.length
        ? this.log(`found subscriptions matching "${term}"`)
        : this.log(`no subscriptions matching "${term}"`)),
      catchError(this.handleError<Subscription[]>('searchSubscriptions', []))
    );
  }

  // Handle errors for all HTTP operations
  private handleError<T>(operation = 'operation', result?: T) {
    return (error: any): Observable<T> => {
      console.error(error); // log error to console
      this.log(`${operation} failed: ${error.message}`); // log to message service
      return of(result as T); // return safe result
    };
  }

  // Add message to the MessageService
  private log(message: string) {
    this.messageService.add(`SubscriptionService: ${message}`);
  }
}
