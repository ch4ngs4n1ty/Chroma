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
  // -------------------------------
  // Dependency Injection
  // -------------------------------
  private location = inject(Location);          // Angular service for browser navigation
  private auth = inject(AuthService);           // Handles user authentication state
  private basket = inject(BasketService);       // Service for managing shopping cart state and API calls
  private needsService = inject(NeedsService);  // Service for retrieving/updating individual Needs (items)

  // -------------------------------
  // Reactive UI State (Angular Signals)
  // -------------------------------
  checkoutLoading = signal(false);            // Indicates checkout operation in progress
  loading = signal(false);                    // Indicates general loading (fetching cart)
  errorMsg = signal<string | null>(null);     // Error message shown in UI (if any)
  successMsg = signal<string | null>(null);   // Success feedback message

  cart = signal<ShoppingCart | null>(null);   // Holds the current user’s cart (fetched from backend)

  // -------------------------------
  // Computed / Derived Signals
  // -------------------------------

  // Total number of items (sum of all line quantities)
  itemCount = computed(() => {
    const c = this.cart();
    return c?.itemsInShoppingCart?.reduce((sum, item) => sum + (item.currentQuantity ?? 0), 0) ?? 0;
  });

  // Total price (delegates to helper function `cartTotal`)
  total = computed(() => cartTotal(this.cart() || undefined));

  // Tracks per-item loading state for "remove" operations.
  // Useful so you can show spinners only on specific item buttons.
  removing = signal<Set<string>>(new Set());
  isRemoving = (name: string) => this.removing().has(name);

  // -------------------------------
  // Lifecycle
  // -------------------------------
  ngOnInit(): void {
    this.loadCart();
  }

  /**
   * Loads the authenticated user’s shopping cart.
   * - Checks if user is logged in.
   * - Fetches their cart from BasketService.
   * - Optionally enriches missing prices by calling NeedsService.
   */
  private loadCart(): void {
    this.errorMsg.set(null);
    this.loading.set(true);

    this.auth.user$.pipe(
      // Wait for current user value
      switchMap(user => {
        if (!user) {
          this.errorMsg.set('You must be logged in to view checkout.');
          this.loading.set(false);
          return of(null);
        }

        // Extract user identity (either `id` or `username`)
        const principal = (user as any).id ?? (user as any).username;

        // Fetch and enrich the user’s cart
        return this.basket.getCart(principal).pipe(
          // Fill in missing item costs
          switchMap(cart => this.enrichCosts(cart)),
          tap(cart => this.cart.set(cart)), // Store in signal
          catchError(() => {
            this.errorMsg.set('Failed to load your cart.');
            return of(null);
          })
        );
      }),
      finalize(() => this.loading.set(false)) // Always turn off loader
    ).subscribe();
  }

  /**
   * Enriches any cart items that have missing or zero costs.
   * Some older entries might not store price, so we:
   *   - Find such items by name
   *   - Fetch their Need details in parallel
   *   - Fill in missing cost values
   */
  private enrichCosts(cart: ShoppingCart | null) {
    if (!cart || !cart.itemsInShoppingCart || cart.itemsInShoppingCart.length === 0) {
      return of(cart);
    }

    const items = cart.itemsInShoppingCart;

    // Collect unique item names where cost is missing or zero
    const namesNeedingPrice = Array.from(
      new Set(
        items
          .filter(it => it == null || !Number(it.cost)) // Missing, NaN, or 0
          .map(it => it.name)
          .filter(Boolean)
      )
    );

    if (namesNeedingPrice.length === 0) {
      return of(cart);
    }

    // Fetch all missing Need entries in parallel
    const lookups$ = namesNeedingPrice.map(name =>
      this.needsService.getNeed(name).pipe(take(1), catchError(() => of(null)))
    );

    // Combine all results into one array using forkJoin
    return forkJoin(lookups$).pipe(
      map(needs => {
        // Build lookup table for cost by item name
        const priceByName = new Map<string, number>();
        needs.forEach(n => {
          if (n && typeof n.cost !== 'undefined' && n.name) {
            priceByName.set(n.name, Number(n.cost));
          }
        });

        // Replace missing costs in cart items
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
      catchError(() => of(cart)) // Fallback to original cart on error
    );
  }

  /**
   * Checkout confirmation flow:
   * 1. Verify user logged in.
   * 2. Reload their cart.
   * 3. For each item, update the related Need record’s currentQuantity.
   * 4. Call BasketService.checkout() to clear the cart.
   * 5. Refresh UI and show success message.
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

            // Build a list of API update calls for each item
            const updates$ = items.map(item => {
              const addQty = Math.max(0, Math.floor(item.currentQuantity ?? 0));
              if (addQty === 0) return of(null);

              // Get the Need, increment its quantity, and update it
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

            // Wait for all updates, then clear the basket and refresh
            return forkJoin(updates$).pipe(
              switchMap(() => this.basket.checkout(principal)), // Clear backend cart
              switchMap(() => this.basket.getCart(principal)),  // Fetch updated (now empty) cart
              switchMap(refreshed => this.enrichCosts(refreshed)), // Optional enrichment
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
      finalize(() => this.checkoutLoading.set(false)) // Turn off loader
    ).subscribe();
  }

  /**
   * Removes one item from the cart.
   * Shows per-item loading indicator during the request.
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

        return this.basket.removeNeed(principal, name).pipe(
          switchMap(() => this.basket.getCart(principal)), // Refresh cart
          switchMap(cart => this.enrichCosts(cart)),       // Enrich (if needed)
          tap(refreshed => {
            this.cart.set(refreshed);
            this.successMsg.set(`Removed "${name}" from your cart.`);
          }),
          catchError(() => {
            this.errorMsg.set(`Could not remove "${name}". Please try again.`);
            return of(null);
          }),
          finalize(() => this.stopRemoving(name)) // Always stop per-item spinner
        );
      })
    ).subscribe();
  }

  // -------------------------------
  // Helpers for "removing" state
  // -------------------------------

  /** Mark item as currently being removed */
  private startRemoving(name: string) {
    this.removing.update(set => {
      const next = new Set(set);
      next.add(name);
      return next;
    });
  }

  /** Clear item from removing set */
  private stopRemoving(name: string) {
    this.removing.update(set => {
      const next = new Set(set);
      next.delete(name);
      return next;
    });
  }

  /** Navigate back to the previous page */
  goBack(): void {
    this.location.back();
  }
}
