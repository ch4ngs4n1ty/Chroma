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
import { BundlesService } from '../services/bundles.service';
import { Bundle } from '../models/bundle';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './checkout.component.html',
  styleUrls: ['./checkout.component.css']
})
export class CheckoutComponent {
  // -------------------------------
  // Dependency Injection
  // -------------------------------
  private location = inject(Location);
  private auth = inject(AuthService);
  private basket = inject(BasketService);
  private needsService = inject(NeedsService);
  private bundlesService = inject(BundlesService);

  // -------------------------------
  // Reactive UI State (Signals)
  // -------------------------------
  checkoutLoading = signal(false);
  loading = signal(false);
  errorMsg = signal<string | null>(null);
  successMsg = signal<string | null>(null);
  clearAllLoading = signal(false);

  cart = signal<ShoppingCart | null>(null);

  // Bundles / discount state
  discountEligible = signal<Set<string>>(new Set());

  // -------------------------------
  // Computed / Derived Signals
  // -------------------------------
  itemCount = computed(() => {
    const c = this.cart();
    return c?.itemsInShoppingCart?.reduce((sum, item) => sum + (item.currentQuantity ?? 0), 0) ?? 0;
  });

  total = computed(() => cartTotal(this.cart() || undefined));

  // Discounted totals
  discountedTotal = computed(() => {
    const c = this.cart();
    if (!c?.itemsInShoppingCart) return 0;
    const eligible = this.discountEligible();
    return c.itemsInShoppingCart.reduce((sum, item) => {
      const qty = Math.max(0, Number(item.currentQuantity) || 0);
      const base = Number(item.cost) || 0;
      const unit = eligible.has(item.name) ? base * 0.95 : base;
      return sum + unit * qty;
    }, 0);
  });

  totalSavings = computed(() => {
    const savings = (this.total() || 0) - (this.discountedTotal() || 0);
    return savings > 0 ? savings : 0;
  });

  // Track per-item removing state (for spinners)
  removing = signal<Set<string>>(new Set());
  isRemoving = (name: string) => this.removing().has(name);

  // -------------------------------
  // Lifecycle
  // -------------------------------
  ngOnInit(): void {
    this.loadCart();
    this.loadBundles();
  }

  /**
   * Load bundle definitions and compute which item names are discount-eligible
   */
  private loadBundles(): void {
    this.bundlesService.getBundles().pipe(take(1), catchError(() => of([] as Bundle[]))).subscribe((bundles: Bundle[]) => {
      const names = new Set<string>();
      (bundles || []).forEach(b => (b?.needNames || []).forEach(n => n && names.add(n)));
      this.discountEligible.set(names);
    });
  }

  /**
   * Loads the authenticated user’s shopping cart and enriches costs if missing.
   */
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
   * Enrich any cart items that have missing or zero costs by fetching Need details.
   */
  private enrichCosts(cart: ShoppingCart | null) {
    if (!cart || !cart.itemsInShoppingCart || cart.itemsInShoppingCart.length === 0) {
      return of(cart);
    }

    const items = cart.itemsInShoppingCart;

    const namesNeedingPrice = Array.from(
      new Set(
        items
          .filter(it => it == null || !Number(it.cost)) // missing, NaN, or 0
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

  /**
   * Checkout flow:
   * - Validates user
   * - Reloads cart
   * - For each item, increments Need.currentQuantity by the item quantity
   * - Clears cart
   * - Shows success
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

  /**
   * Decrease the quantity of a line item by ONE.
   * If quantity reaches zero, the line is removed (handled by BasketService.decrement()).
   */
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

        // ✅ Use decrement (–1) instead of DELETE-entire-item
        return this.basket.decrement(principal, name).pipe(
          // decrement() already writes to backend and returns the updated local cart;
          // still, we can re-fetch from server for consistency if desired:
          switchMap(() => this.basket.getCart(principal)),
          switchMap(cart => this.enrichCosts(cart)),
          tap(refreshed => {
            this.cart.set(refreshed);
            this.successMsg.set(`Decreased quantity of "${name}" by 1.`);
          }),
          catchError(() => {
            this.errorMsg.set(`Could not decrease "${name}". Please try again.`);
            return of(null);
          }),
          finalize(() => this.stopRemoving(name))
        );
      })
    ).subscribe();
  }

  // -------------------------------
  // Helpers for "removing" state
  // -------------------------------
  private startRemoving(name: string) {
    this.removing.update(set => {
      const next = new Set(set);
      next.add(name);
      return next;
    });
  }

  private stopRemoving(name: string) {
    this.removing.update(set => {
      const next = new Set(set);
      next.delete(name);
      return next;
    });
  }

  /** Navigate back to previous page */
  goBack(): void {
    this.location.back();
  }

  /**
   * Remove all items from the cart with confirmation and a success toast.
   */
  removeAll(): void {
    this.errorMsg.set(null);
    this.successMsg.set(null);

    const ok = window.confirm('Remove all items from your cart?');
    if (!ok) return;

    this.clearAllLoading.set(true);

    this.auth.user$.pipe(
      take(1),
      switchMap(user => {
        if (!user) {
          this.errorMsg.set('You must be logged in to modify your cart.');
          return of(null);
        }
        const principal = (user as any).id ?? (user as any).username;
        const empty: ShoppingCart = { itemsInShoppingCart: [] };
        return this.basket.setCart(principal, empty).pipe(
          switchMap(() => this.basket.getCart(principal)),
          switchMap(cart => this.enrichCosts(cart)),
          tap(cart => {
            this.cart.set(cart);
            this.successMsg.set('Removed all items from your cart.');
          }),
          catchError(() => {
            this.errorMsg.set('Failed to clear your cart. Please try again.');
            return of(null);
          })
        );
      }),
      finalize(() => this.clearAllLoading.set(false))
    ).subscribe();
  }
}
