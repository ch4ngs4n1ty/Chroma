import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { ShoppingCart, needPayload } from '../models/basket';
import { Need } from '../models/needs';
import { switchMap } from 'rxjs/operators';


@Injectable({ providedIn: 'root' })
export class BasketService {
  private http = inject(HttpClient);
  private readonly baseUrl = `http://localhost:8080/users`;

  /** GET /users/{id}/cart */
  getCart(userId: string | number): Observable<ShoppingCart> {
    return this.http.get<ShoppingCart>(`${this.baseUrl}/${encodeURIComponent(String(userId))}/cart`);
  }

  /** PUT /users/{id}/cart  (replace entire cart) */
  setCart(userId: string | number, cart: ShoppingCart): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${encodeURIComponent(String(userId))}/cart`, cart);
  }

  /** POST /users/{id}/cart/items (add one item) */
  // Add quantity param with default = 1
  addNeed(userId: string | number, need: Need | string, quantity = 1): Observable<void> {
    const name = typeof need === 'string' ? need : need.name;
    const cost = typeof need === 'string' ? undefined : need.cost;

    // Whitelist fields and force the quantity
    const body: any = { name, currentQuantity: quantity };
    if (typeof cost !== 'undefined') body.cost = cost; // include price if available

    return this.http.post<void>(
      `${this.baseUrl}/${encodeURIComponent(String(userId))}/cart/items`,
      body
    );
  }



  /** DELETE /users/{id}/cart/items (remove one item) — DELETE with body */
  removeNeed(userId: string | number, need: Need | string): Observable<void> {
    const body: Partial<Need> = typeof need === 'string' ? { name: need } : { name: need.name };
    return this.http.request<void>('DELETE', `${this.baseUrl}/${encodeURIComponent(String(userId))}/cart/items`, { body });
  }

  /* Convenience helpers that emulate increment/decrement by PUT-ing a new cart */

  increment(userId: string | number, needName: string): Observable<ShoppingCart> {
    return this.getCart(userId).pipe(
      map(cart => {
        const items = cart.itemsInShoppingCart ?? [];
        const idx = items.findIndex(n => n.name === needName);
        if (idx >= 0) items[idx] = { ...items[idx], currentQuantity: (items[idx].currentQuantity ?? 0) + 1 };
        return { itemsInShoppingCart: items };
      }),
      // write back
      // Note: fire-and-forget; chain another getCart() if you want the fresh value
      // but returning the local mutated copy keeps the UI snappy
      // You can switch to switchMap(() => this.getCart(userId)) if you prefer re-fetch
      (updated$: any) => updated$.pipe(
        // @ts-ignore
        switchMap((updated: ShoppingCart) => this.setCart(userId, updated).pipe(map(() => updated)))
      )
    );
  }

  decrement(userId: string | number, needName: string): Observable<ShoppingCart> {
    return this.getCart(userId).pipe(
      map(cart => {
        let items = cart.itemsInShoppingCart ?? [];
        const idx = items.findIndex(n => n.name === needName);
        if (idx >= 0) {
          const nextQty = (items[idx].currentQuantity ?? 0) - 1;
          if (nextQty <= 0) {
            items = items.filter((_, i) => i !== idx);
          } else {
            items[idx] = { ...items[idx], currentQuantity: nextQty };
          }
        }
        return { itemsInShoppingCart: items };
      }),
      // write back
      (updated$: any) => updated$.pipe(
        // @ts-ignore
        switchMap((updated: ShoppingCart) => this.setCart(userId, updated).pipe(map(() => updated)))
      )
    );
  }

  /** “Checkout” isn’t exposed by your controller; emulate by clearing and PUT-ing */
  checkout(userId: string | number): Observable<void> {
    const empty: ShoppingCart = { itemsInShoppingCart: [] };
    return this.setCart(userId, empty);
  }
}
