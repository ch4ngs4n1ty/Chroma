import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { ShoppingCart, needPayload } from '../models/basket';
import { Need } from '../models/needs';

@Injectable({ providedIn: 'root' })
export class BasketService {
  private readonly baseUrl = `$http://localhost:8080/cart`;

  constructor(private http: HttpClient) {}

  /** GET /cart/{username} */
  getCart(username: string): Observable<ShoppingCart> {
    return this.http.get<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(username)}`);
  }

  /** POST /cart/{username}/add/need */
  addNeed(username: string, need: Need | string): Observable<ShoppingCart> {
    const body: Partial<Need> = typeof need === 'string' ? needPayload(need) : need;
    return this.http.post<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(username)}/add/need`, body);
  }

  /** POST /cart/{username}/delete/need */
  removeNeed(username: string, need: Need | string): Observable<ShoppingCart> {
    const body: Partial<Need> = typeof need === 'string' ? needPayload(need) : { name: need.name };
    return this.http.post<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(username)}/delete/need`, body);
  }

  /** PUT /cart/{username}/increment */
  increment(username: string, need: Need | string): Observable<ShoppingCart> {
    const body: Partial<Need> = typeof need === 'string' ? needPayload(need, 1) : { name: need.name, currentQuantity: 1 };
    return this.http.put<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(username)}/increment`, body);
  }

  /** PUT /cart/{username}/decrement */
  decrement(username: string, need: Need | string): Observable<ShoppingCart> {
    const body: Partial<Need> = typeof need === 'string' ? needPayload(need, 1) : { name: need.name, currentQuantity: 1 };
    return this.http.put<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(username)}/decrement`, body);
  }

  /** POST /cart/{username}/checkout */
  checkout(username: string): Observable<ShoppingCart> {
    return this.http.post<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(username)}/checkout`, {});
  }

  /** Convenience: get item count from latest cart */
  getItemCount(username: string): Observable<number> {
    return this.getCart(username).pipe(map(cart => cart.itemsInShoppingCart?.reduce((s, n) => s + (n.currentQuantity ?? 0), 0) ?? 0));
  }

  /** Convenience: get total cost from latest cart */
  getTotal(username: string): Observable<number> {
    return this.getCart(username).pipe(map(cart => cart.itemsInShoppingCart?.reduce((s, n) => s + n.cost * (n.currentQuantity ?? 0), 0) ?? 0));
  }
}
