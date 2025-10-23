import { Component, inject, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Location } from '@angular/common';
import { switchMap, of, catchError, tap, finalize, map } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { BasketService } from '../services/basket.service';
import { ShoppingCart, cartTotal } from '../models/basket';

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

  // UI state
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
    this.loading.set(true);

    this.auth.user$.pipe(
      switchMap(user => {
        if (!user) {
          this.errorMsg.set('You must be logged in to checkout.');
          return of(null);
        }
        const principal = user.id ?? user.username;

        // POST /users/{id}/cart/checkout, then re-fetch to show cleared cart
        return this.basket.checkout(principal).pipe(
          switchMap(() => this.basket.getCart(principal)),
          tap(refreshed => {
            this.cart.set(refreshed);
            this.successMsg.set('Checkout successful! Thank you for your support.');
          }),
          catchError(() => {
            this.errorMsg.set('Checkout failed. Please try again.');
            return of(null);
          })
        );
      }),
      finalize(() => this.loading.set(false))
    ).subscribe();
  }

  goBack(): void {
    this.location.back();
  }
}
