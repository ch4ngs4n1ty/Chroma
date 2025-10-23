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
  // Used to easily bind template states and control loaders, errors, and messages.
  checkoutLoading = signal(false);     // true while checkout request is running
  loading = signal(false);             // true while fetching cart
  errorMsg = signal<string | null>(null);   // error feedback
  successMsg = signal<string | null>(null); // success feedback

  // The current shopping cart data
  cart = signal<ShoppingCart | null>(null);

  // --- Derived reactive values ---
  // Automatically recalculates whenever `cart()` changes.
  itemCount = computed(() => {
    const c = this.cart();
    // Sum all item quantities in the cart
    return c?.itemsInShoppingCart?.reduce((s, n) => s + (n.currentQuantity ?? 0), 0) ?? 0;
  });

  // Computes the total cost of all items using shared cartTotal utility
  total = computed(() => cartTotal(this.cart() || undefined));

  // --- Lifecycle Hook ---
  ngOnInit(): void {
    this.loadCart(); // Fetch user's cart on component load
  }

  /**
   * Load the authenticated user's shopping cart
   * - Displays loading spinner while fetching
   * - Handles not-logged-in case
   * - Catches and shows error messages
   */
  private loadCart(): void {
    this.errorMsg.set(null);
    this.loading.set(true);

    this.auth.user$.pipe(
      switchMap(user => {
        if (!user) {
          // User not logged in
          this.errorMsg.set('You must be logged in to view checkout.');
          this.loading.set(false);
          return of(null);
        }

        // Determine the principal identifier (id or username)
        const principal = user.id ?? user.username;

        // Fetch the cart from BasketService
        return this.basket.getCart(principal).pipe(
          tap(cart => this.cart.set(cart)), // update local signal
          catchError(() => {
            this.errorMsg.set('Failed to load your cart.');
            return of(null);
          })
        );
      }),
      finalize(() => this.loading.set(false)) // Always stop loading spinner
    ).subscribe();
  }

  /**
   * Confirms checkout and performs the following:
   * 1. Validates user authentication
   * 2. Fetches latest cart items
   * 3. Updates inventory quantities in NeedsService
   * 4. Clears the cart (checkout)
   * 5. Updates local state and displays result
   */
  confirmCheckout(): void {
    this.errorMsg.set(null);
    this.successMsg.set(null);
    this.checkoutLoading.set(true); // show loader for checkout action

    this.auth.user$.pipe(
      take(1), // only need one emission (the current user)
      switchMap(user => {
        if (!user) {
          this.errorMsg.set('You must be logged in to checkout.');
          return of(null);
        }

        const principal = (user as any).id ?? (user as any).username;

        // Refetch the cart to ensure latest data
        return this.basket.getCart(principal).pipe(
          switchMap(cart => {
            const items = cart?.itemsInShoppingCart ?? [];

            // If cart is empty, abort checkout
            if (items.length === 0) {
              this.errorMsg.set('Your cart is empty.');
              return of(null);
            }

            // --- For each item, update the corresponding Need quantity ---
            const updates$ = items.map(item => {
              const addQty = Math.max(0, Math.floor(item.currentQuantity ?? 0));
              if (addQty === 0) return of(null); // skip invalid quantities

              return this.needsService.getNeed(item.name).pipe(
                take(1),
                switchMap((need: Need | null | undefined) => {
                  if (!need) return of(null); // skip if need not found
                  const nextCurrent = (Number(need.currentQuantity) || 0) + addQty;

                  // Create updated need object with incremented quantity
                  const updated: Need = { ...need, currentQuantity: nextCurrent };

                  // Save the updated Need back to backend
                  return this.needsService.updateNeed(updated).pipe(take(1));
                })
              );
            });

            // --- Run all item updates concurrently ---
            return forkJoin(updates$).pipe(
              // Once all needs are updated, perform checkout (clear cart)
              switchMap(() => this.basket.checkout(principal)),
              // Refetch updated cart (should now be empty)
              switchMap(() => this.basket.getCart(principal)),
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
      finalize(() => this.checkoutLoading.set(false)) // stop loader after completion
    ).subscribe();
  }

  /** Simple navigation utility to return to previous page */
  goBack(): void {
    this.location.back();
  }

  // --- Item Removal Handling ---

  // Track which cart items are currently being removed (for disabling buttons)
  removing = signal<Set<string>>(new Set());

  // Helper function used in the template
  isRemoving = (name: string) => this.removing().has(name);

  /** Mark an item as being removed */
  private startRemoving(name: string) {
    this.removing.update(s => {
      const next = new Set(s);
      next.add(name);
      return next;
    });
  }

  /** Mark item removal as finished */
  private stopRemoving(name: string) {
    this.removing.update(s => {
      const next = new Set(s);
      next.delete(name);
      return next;
    });
  }

  /**
   * Remove a single item from the cart.
   * - Shows per-item loader
   * - Updates cart state and success message
   * - Handles not-logged-in and error states
   */
  removeItem(name: string): void {
    this.errorMsg.set(null);
    this.successMsg.set(null);
    this.startRemoving(name); // indicate this item is in progress

    this.auth.user$.pipe(
      take(1),
      switchMap(user => {
        if (!user) {
          this.stopRemoving(name);
          this.errorMsg.set('You must be logged in to modify your cart.');
          return of(null);
        }

        const principal = (user as any).id ?? (user as any).username;

        // Call backend to remove the item from the cart
        return this.basket.removeNeed(principal, name).pipe(
          // Refresh cart after successful removal
          switchMap(() => this.basket.getCart(principal)),
          tap(refreshed => {
            this.cart.set(refreshed);
            this.successMsg.set(`Removed "${name}" from your cart.`);
          }),
          catchError(() => {
            this.errorMsg.set(`Could not remove "${name}". Please try again.`);
            return of(null);
          }),
          finalize(() => this.stopRemoving(name)) // always stop removal indicator
        );
      })
    ).subscribe();
  }
}
