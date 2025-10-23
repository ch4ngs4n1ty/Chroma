import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { ShoppingCart } from '../models/basket';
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

  /**
   * POST /users/{id}/cart/items (add one or more of an item)
   * - If `quantity` provided, use that
   * - Else, if `need.currentQuantity` provided, use that
   * - Else, default to 1
   * Body: { name, currentQuantity, cost? }
   */
  addNeed(userId: string | number, need: Need | string, quantity?: number): Observable<void> {
    const name = typeof need === 'string' ? need : need.name;
    const cost = typeof need === 'string' ? undefined : need.cost;
    const fallbackQty = typeof need === 'string' ? 1 : (need.currentQuantity ?? 1);

    let qty = typeof quantity === 'number' ? quantity : fallbackQty;
    qty = Math.max(1, Math.floor(qty)); // coerce to positive integer

    const body: any = { name, currentQuantity: qty };
    if (typeof cost !== 'undefined') body.cost = cost;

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
      (updated$: any) => updated$.pipe(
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
      (updated$: any) => updated$.pipe(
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
