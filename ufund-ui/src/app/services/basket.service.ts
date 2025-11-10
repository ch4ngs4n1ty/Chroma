import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { ShoppingCart } from '../models/basket';
import { Need } from '../models/needs';
import { switchMap } from 'rxjs/operators';

@Injectable({ providedIn: 'root' })
export class BasketService {
  private http = inject(HttpClient);

  /**
   * Base API URL for user/cart endpoints.
   * TIP: consider moving this to environment.ts for prod/dev switching.
   */
  private readonly baseUrl = `http://localhost:8080/users`;

  // ---------------------------------------------------------------------------
  // Reads / Writes
  // ---------------------------------------------------------------------------

  /**
   * GET /users/{id}/cart
   * Fetch the current cart for a user.
   *
   * @param userId - numeric or string user identifier.
   */
  getCart(userId: string | number): Observable<ShoppingCart> {
    return this.http.get<ShoppingCart>(
      `${this.baseUrl}/${encodeURIComponent(String(userId))}/cart`
    );
  }

  /**
   * PUT /users/{id}/cart
   * Replace the entire cart with a new value.
   *
   * @param userId - user identifier
   * @param cart - full cart payload to persist
   */
  setCart(userId: string | number, cart: ShoppingCart): Observable<void> {
    return this.http.put<void>(
      `${this.baseUrl}/${encodeURIComponent(String(userId))}/cart`,
      cart
    );
  }

  /**
   * POST /users/{id}/cart/items
   * Add one or more units of an item to the cart.
   *
   * Quantity resolution rules:
   *  - If `quantity` is provided, use it.
   *  - Else, if `need.currentQuantity` is present, use it.
   *  - Else, default to 1.
   *
   * Body shape: { name, currentQuantity, cost? }
   * (cost is included when available to avoid a subsequent price-lookup)
   *
   * @param userId - user identifier
   * @param need - the Need object or just its name
   * @param quantity - optional explicit quantity to add
   */
  addNeed(
    userId: string | number,
    need: Need | string,
    quantity?: number,
    options?: { bundleId?: string }
  ): Observable<void> {
    const name = typeof need === 'string' ? need : need.name;
    const cost = typeof need === 'string' ? undefined : need.cost;
    const fallbackQty = typeof need === 'string' ? 1 : (need.currentQuantity ?? 1);

    // Coerce to a positive integer (guards against floats/negatives/NaN)
    let qty = typeof quantity === 'number' ? quantity : fallbackQty;
    qty = Math.max(1, Math.floor(qty));

    const body: any = { name, currentQuantity: qty };
    if (typeof cost !== 'undefined') body.cost = cost;
    if (options?.bundleId) body.bundleId = options.bundleId;

    return this.http.post<void>(
      `${this.baseUrl}/${encodeURIComponent(String(userId))}/cart/items`,
      body
    );
  }

  /**
   * DELETE /users/{id}/cart/items
   * Remove one item from the cart by name.
   * Note: uses DELETE with a body (supported by HttpClient); ensure server/CORS allow it.
   *
   * @param userId - user identifier
   * @param need - Need or string name; only `name` is sent
   */
  removeNeed(userId: string | number, need: Need | string): Observable<void> {
    const body: Partial<Need> =
      typeof need === 'string' ? { name: need } : { name: need.name };

    return this.http.request<void>(
      'DELETE',
      `${this.baseUrl}/${encodeURIComponent(String(userId))}/cart/items`,
      { body }
    );
  }

  // ---------------------------------------------------------------------------
  // Convenience helpers (client-side increment/decrement)
  // These emulate quantity changes by: GET cart -> compute new cart -> PUT cart.
  // This favors a simple backend at the cost of a larger payload per change.
  // ---------------------------------------------------------------------------

  /**
   * Increment the quantity of a specific item by 1.
   * Returns the updated cart after the PUT succeeds.
   *
   * @param userId - user identifier
   * @param needName - item name to increment
   */
  increment(userId: string | number, needName: string): Observable<ShoppingCart> {
    return this.getCart(userId).pipe(
      // Compute a new cart with the increment applied
      map(cart => {
        const items = cart.itemsInShoppingCart ?? [];
        const idx = items.findIndex(n => n.name === needName);
        if (idx >= 0) {
          items[idx] = {
            ...items[idx],
            currentQuantity: (items[idx].currentQuantity ?? 0) + 1
          };
        }
        // NOTE: If the item does not exist, we currently do nothing.
        // You could choose to insert it here with qty=1.
        return { itemsInShoppingCart: items };
      }),
      // Persist the new cart, then map to the updated value
      (updated$: any) =>
        updated$.pipe(
          switchMap((updated: ShoppingCart) =>
            this.setCart(userId, updated).pipe(map(() => updated))
          )
        )
    );
  }

  /**
   * Decrement the quantity of a specific item by 1.
   * - If quantity drops to 0, remove the item from the cart.
   * Returns the updated cart after the PUT succeeds.
   *
   * @param userId - user identifier
   * @param needName - item name to decrement
   */
  decrement(userId: string | number, needName: string): Observable<ShoppingCart> {
    return this.getCart(userId).pipe(
      map(cart => {
        let items = cart.itemsInShoppingCart ?? [];
        const idx = items.findIndex(n => n.name === needName);
        if (idx >= 0) {
          const nextQty = (items[idx].currentQuantity ?? 0) - 1;
          if (nextQty <= 0) {
            // Remove item entirely when it hits zero
            items = items.filter((_, i) => i !== idx);
          } else {
            items[idx] = { ...items[idx], currentQuantity: nextQty };
          }
        }
        return { itemsInShoppingCart: items };
      }),
      (updated$: any) =>
        updated$.pipe(
          switchMap((updated: ShoppingCart) =>
            this.setCart(userId, updated).pipe(map(() => updated))
          )
        )
    );
  }

  /**
   * Emulate a “checkout” by clearing the cart and PUT-ing the empty payload.
   * If your backend later exposes a dedicated POST /checkout, switch to it here.
   *
   * @param userId - user identifier
   */
  checkout(userId: string | number): Observable<void> {
    const empty: ShoppingCart = { itemsInShoppingCart: [] };
    return this.setCart(userId, empty);
  }
}
