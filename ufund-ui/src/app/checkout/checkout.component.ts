import { Component, inject, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Location } from '@angular/common';
import { switchMap, of, catchError, tap, finalize, map, take, forkJoin} from 'rxjs';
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
  private location = inject(Location);
  private auth = inject(AuthService);
  private basket = inject(BasketService);
  private needsService = inject(NeedsService);


  // UI state
  checkoutLoading = signal(false);
  loading = signal(false);
  errorMsg = signal<string | null>(null);
  successMsg = signal<string | null>(null);

  // Keep the latest cart in a signal for easy template binding
  cart = signal<ShoppingCart | null>(null);

  // Derived values for template
  itemCount = computed(() => {
    const c = this.cart();
    return c?.itemsInShoppingCart?.reduce((s, n) => s + (n.currentQuantity ?? 0), 0) ?? 0;
  });
  total = computed(() => cartTotal(this.cart() || undefined));

  ngOnInit(): void {
    this.loadCart();
  }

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
        // Prefer user.id; fall back to username if you haven't wired id yet
        const principal = user.id ?? user.username;

        return this.basket.getCart(principal).pipe(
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

  confirmCheckout(): void {
    this.errorMsg.set(null);
    this.successMsg.set(null);
    this.checkoutLoading.set(true);   // ← use the action-specific loader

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
      finalize(() => this.checkoutLoading.set(false))  // ← turn it off when done
    ).subscribe();
  }




  goBack(): void {
    this.location.back();
  }

  // Track which items are in-flight for removal
  removing = signal<Set<string>>(new Set());

  // helper for template
  isRemoving = (name: string) => this.removing().has(name);

  // optionally show per-item busy text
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
}
