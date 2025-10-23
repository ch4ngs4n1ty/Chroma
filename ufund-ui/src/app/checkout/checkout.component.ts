import { Component, inject, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Location } from '@angular/common';
import { switchMap, of, catchError, tap, finalize, map, take, forkJoin } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { BasketService } from '../services/basket.service';
import { ShoppingCart, cartTotal } from '../models/basket';
import { NeedsService } from '../services/needs.service';
import { Need } from '../models/needs';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './checkout.component.html',
  styleUrls: ['./checkout.component.css']
})
export class CheckoutComponent {
  // --- Dependency Injection ---
  private location = inject(Location);
  private auth = inject(AuthService);
  private basket = inject(BasketService);
  private needsService = inject(NeedsService);

  // --- Reactive UI state signals ---
  checkoutLoading = signal(false);           // true while checkout request is running
  loading = signal(false);                   // true while fetching cart
  errorMsg = signal<string | null>(null);   // error feedback
  successMsg = signal<string | null>(null); // success feedback

  // The current shopping cart data
  cart = signal<ShoppingCart | null>(null);

  // --- Derived reactive values ---
  itemCount = computed(() => {
    const c = this.cart();
    return c?.itemsInShoppingCart?.reduce((s, n) => s + (n.currentQuantity ?? 0), 0) ?? 0;
  });

  total = computed(() => cartTotal(this.cart() || undefined));

  // Track which cart items are being removed (per-item loading state)
  removing = signal<Set<string>>(new Set());
  isRemoving = (name: string) => this.removing().has(name);

  // --- Lifecycle ---
  ngOnInit(): void {
    this.loadCart();
  }

  /** Load the authenticated user's shopping cart and enrich any missing prices */
  private loadCart(): void {
    this.errorMsg.set(null);
    this.loading.set(true);

    this.auth.user$.pipe(
      switchMap(user => {
        if (!user) {
          this.errorMsg.set('You must be logged in to view checkout.');
          this.loading.set(false);
          return of(null);
        }

        const principal = (user as any).id ?? (user as any).username;

        return this.basket.getCart(principal).pipe(
          // Enrich missing/zero costs by looking up Needs and filling price
          switchMap(cart => this.enrichCosts(cart)),
          tap(cart => this.cart.set(cart)),
          catchError(() => {
            this.errorMsg.set('Failed to load your cart.');
            return of(null);
          })
        );
      }),
      finalize(() => this.loading.set(false))
    ).subscribe();
  }

  /**
   * Enrich any cart items that have missing/zero cost by fetching the Need(s)
   * and filling in the `cost`. New items added via BasketService already carry cost,
   * but older entries might not.
   */
  private enrichCosts(cart: ShoppingCart | null) {
    if (!cart || !cart.itemsInShoppingCart || cart.itemsInShoppingCart.length === 0) {
      return of(cart);
    }

    const items = cart.itemsInShoppingCart;
    const namesNeedingPrice = Array.from(
      new Set(
        items
          .filter(it => it == null || !Number(it.cost)) // missing/NaN/0
          .map(it => it.name)
          .filter(Boolean)
      )
    );

    if (namesNeedingPrice.length === 0) {
      return of(cart);
    }

    const lookups$ = namesNeedingPrice.map(name =>
      this.needsService.getNeed(name).pipe(take(1), catchError(() => of(null)))
    );

    return forkJoin(lookups$).pipe(
      map(needs => {
        const priceByName = new Map<string, number>();
        needs.forEach(n => {
          if (n && typeof n.cost !== 'undefined' && n.name) {
            priceByName.set(n.name, Number(n.cost));
          }
        });

        const enriched: ShoppingCart = {
          ...cart,
          itemsInShoppingCart: items.map(it => {
            if (!it) return it;
            const currentCost = Number(it.cost);
            if (!currentCost) {
              const filled = priceByName.get(it.name);
              if (typeof filled === 'number' && !Number.isNaN(filled)) {
                return { ...it, cost: filled };
              }
            }
            return it;
          })
        };

        return enriched;
      }),
      catchError(() => of(cart))
    );
  }

  /** Confirm checkout:
   *  - Refresh cart
   *  - For each line, update Need.currentQuantity += line.currentQuantity
   *  - Clear the cart
   *  - Refresh UI
   */
  confirmCheckout(): void {
    this.errorMsg.set(null);
    this.successMsg.set(null);
    this.checkoutLoading.set(true);

    this.auth.user$.pipe(
      take(1),
      switchMap(user => {
        if (!user) {
          this.errorMsg.set('You must be logged in to checkout.');
          return of(null);
        }

        const principal = (user as any).id ?? (user as any).username;

        return this.basket.getCart(principal).pipe(
          switchMap(cart => {
            const items = cart?.itemsInShoppingCart ?? [];
            if (items.length === 0) {
              this.errorMsg.set('Your cart is empty.');
              return of(null);
            }

            const updates$ = items.map(item => {
              const addQty = Math.max(0, Math.floor(item.currentQuantity ?? 0));
              if (addQty === 0) return of(null);

              return this.needsService.getNeed(item.name).pipe(
                take(1),
                switchMap((need: Need | null | undefined) => {
                  if (!need) return of(null);
                  const nextCurrent = (Number(need.currentQuantity) || 0) + addQty;
                  const updated: Need = { ...need, currentQuantity: nextCurrent };
                  return this.needsService.updateNeed(updated).pipe(take(1));
                })
              );
            });

            return forkJoin(updates$).pipe(
              switchMap(() => this.basket.checkout(principal)),
              switchMap(() => this.basket.getCart(principal)),
              // Enrich (should be empty after checkout, but harmless to run)
              switchMap(refreshed => this.enrichCosts(refreshed)),
              tap(refreshed => {
                this.cart.set(refreshed);
                this.successMsg.set('Checkout successful! Inventory updated and cart cleared.');
              }),
              catchError(err => {
                console.error('checkout flow failed', err);
                this.errorMsg.set('Checkout failed while updating items. Please try again.');
                return of(null);
              })
            );
          })
        );
      }),
      finalize(() => this.checkoutLoading.set(false))
    ).subscribe();
  }

  /** Remove a single item from the cart (with per-item loading state) */
  removeItem(name: string): void {
    this.errorMsg.set(null);
    this.successMsg.set(null);
    this.startRemoving(name);

    this.auth.user$.pipe(
      take(1),
      switchMap(user => {
        if (!user) {
          this.stopRemoving(name);
          this.errorMsg.set('You must be logged in to modify your cart.');
          return of(null);
        }

        const principal = (user as any).id ?? (user as any).username;

        return this.basket.removeNeed(principal, name).pipe(
          switchMap(() => this.basket.getCart(principal)),
          switchMap(cart => this.enrichCosts(cart)),
          tap(refreshed => {
            this.cart.set(refreshed);
            this.successMsg.set(`Removed "${name}" from your cart.`);
          }),
          catchError(() => {
            this.errorMsg.set(`Could not remove "${name}". Please try again.`);
            return of(null);
          }),
          finalize(() => this.stopRemoving(name))
        );
      })
    ).subscribe();
  }

  // --- helpers for per-item remove state ---
  private startRemoving(name: string) {
    this.removing.update(s => {
      const next = new Set(s);
      next.add(name);
      return next;
    });
  }

  private stopRemoving(name: string) {
    this.removing.update(s => {
      const next = new Set(s);
      next.delete(name);
      return next;
    });
  }

  /** Simple navigation utility */
  goBack(): void {
    this.location.back();
  }
}
