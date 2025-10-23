// src/app/services/basket.service.ts
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { ShoppingCart, needPayload } from '../models/basket';
import { Need } from '../models/needs';

@Injectable({ providedIn: 'root' })
export class BasketService {
  private http = inject(HttpClient);

  // If you don't have environment.apiUrl, replace with 'http://localhost:8080'
  private readonly baseUrl = `$http://localhost:8080/users`;

  /** GET /users/{userId}/cart */
  getCart(userId: string): Observable<ShoppingCart> {
    return this.http.get<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(userId)}/cart`);
  }

  /** POST /users/{userId}/cart/add */
  addNeed(userId: string, need: Need | string): Observable<ShoppingCart> {
    const body: Partial<Need> = typeof need === 'string' ? needPayload(need) : need;
    return this.http.post<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(userId)}/cart/add`, body);
  }

  /** POST /users/{userId}/cart/remove */
  removeNeed(userId: string, need: Need | string): Observable<ShoppingCart> {
    const body: Partial<Need> = typeof need === 'string' ? { name: need } : { name: need.name };
    return this.http.post<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(userId)}/cart/remove`, body);
  }

  /** PUT /users/{userId}/cart/increment */
  increment(userId: string, need: Need | string): Observable<ShoppingCart> {
    const body: Partial<Need> = typeof need === 'string'
      ? { name: need, currentQuantity: 1 }
      : { name: need.name, currentQuantity: 1 };
    return this.http.put<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(userId)}/cart/increment`, body);
  }

  /** PUT /users/{userId}/cart/decrement */
  decrement(userId: string, need: Need | string): Observable<ShoppingCart> {
    const body: Partial<Need> = typeof need === 'string'
      ? { name: need, currentQuantity: 1 }
      : { name: need.name, currentQuantity: 1 };
    return this.http.put<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(userId)}/cart/decrement`, body);
  }

  /** POST /users/{userId}/cart/checkout */
  checkout(userId: string): Observable<ShoppingCart> {
    return this.http.post<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(userId)}/cart/checkout`, {});
  }

  /** Helpers */
  getItemCount(userId: string): Observable<number> {
    return this.getCart(userId).pipe(
      map(cart => cart.itemsInShoppingCart?.reduce((s, n) => s + (n.currentQuantity ?? 0), 0) ?? 0)
    );
  }

  getTotal(userId: string): Observable<number> {
    return this.getCart(userId).pipe(
      map(cart => cart.itemsInShoppingCart?.reduce((s, n) => s + (n.cost * (n.currentQuantity ?? 0)), 0) ?? 0)
    );
  }
}
