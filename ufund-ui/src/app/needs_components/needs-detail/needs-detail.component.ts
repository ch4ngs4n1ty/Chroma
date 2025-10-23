import { Component } from '@angular/core';
import { NgIf, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { Location } from '@angular/common';
import { map, switchMap, take } from 'rxjs/operators';
import { of } from 'rxjs';

import { NeedsService } from '../../services/needs.service';
import { BasketService } from '../../services/basket.service';
import { AuthService } from '../../services/auth.service';
import type { Need } from '../../models/needs';

@Component({
  selector: 'app-needs-detail',
  standalone: true,
  // Standalone component: declare its own dependencies here
  imports: [CommonModule, FormsModule, RouterModule, NgIf],
  templateUrl: './needs-detail.component.html',
  styleUrls: ['./needs-detail.component.css']
})
export class NeedsDetailComponent {
  /** The Need currently displayed/edited. Undefined until resolved. */
  need: Need | undefined;

  /** Quantity to add to cart (bound to a number input). */
  qty = 1;

  // ---------------------------------
  // Role/permission observables
  // ---------------------------------
  /** True for managers/admins; used to show edit/delete affordances. */
  isAdmin$   = this.auth.isManager$;

  /** True for regular helpers (non-admin); can add to cart. */
  isHelper$  = this.auth.isHelper$;

  /** Helpers are allowed to add to cart; keeps template intent explicit. */
  showAddToCart$ = this.isHelper$;

  /** UI flags for async operations. */
  adding = false;
  deleting = false;

  constructor(
    private route: ActivatedRoute,
    private needsService: NeedsService,
    private basket: BasketService,
    private auth: AuthService,
    private location: Location
  ) {}

  // ---------------------------------
  // Lifecycle
  // ---------------------------------
  /**
   * Resolve Need either by exact name param or slug param:
   * - Routes supported: /needs/:name or /needs/:slug
   * - First try direct fetch by param; if not found, resolve by slug.
   * Note: `take(1)` ensures each observable completes (no manual unsubscribe needed).
   */
  ngOnInit(): void {
    // Read either "name" or "slug" from the route
    const param =
      this.route.snapshot.paramMap.get('name') ??
      this.route.snapshot.paramMap.get('slug');

    if (!param) return;

    this.needsService.getNeed(param).pipe(
      take(1),
      // If direct lookup returns null/undefined, try slug resolution
      switchMap(n => (n ? of(n) : this.resolveBySlug(param)))
    ).subscribe(n => (this.need = n || undefined));
  }

  // ---------------------------------
  // Utilities
  // ---------------------------------
  /** Convert a Need name to a URL-safe slug (mirrors the list page util). */
  private toSlug(name: string): string {
    return (name || '')
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  /**
   * Resolve a Need by its slug:
   * - Fetch all needs
   * - Find the one whose slug matches
   * - Re-fetch by canonical name to get the authoritative record
   */
  private resolveBySlug(slug: string) {
    return this.needsService.getNeeds().pipe(
      map(list => (list || []).find(n => this.toSlug(n.name) === slug)),
      switchMap(match =>
        match ? this.needsService.getNeed(match.name) : of(undefined)
      )
    );
  }

  /** Navigate back (history.back). */
  goBack(): void {
    this.location.back();
  }

  // ---------------------------------
  // Admin edit/save
  // ---------------------------------
  /**
   * Persist edits to the current Need.
   * Assumes fields are two-way bound in the template (ngModel).
   */
  save(): void {
    if (!this.need) return;
    this.needsService.updateNeed(this.need)
      .pipe(take(1))
      .subscribe(() => this.goBack());
  }

  // ---------------------------------
  // Cart integration (Helpers)
  // ---------------------------------
  /**
   * Add the current Need to the user's basket with the chosen quantity.
   * - Guards against invalid qty
   * - Reads current user from AuthService
   * - Delegates to BasketService which also includes item cost
   * - Uses `take(1)` to auto-complete subscriptions
   */
  addToCart(): void {
    if (!this.need || this.qty < 1) return;

    this.adding = true;

    this.auth.user$.pipe(take(1)).subscribe(user => {
      if (!user) { this.adding = false; return; }
      const principal = (user as any).id ?? (user as any).username;

      // ✅ Pass the quantity explicitly; backend/service will handle cost & merge logic
      this.basket.addNeed(principal, this.need!, this.qty)
        .pipe(take(1))
        .subscribe({
          next: () => { this.adding = false; },
          error: () => { this.adding = false; }
        });
    });
  }

  // ---------------------------------
  // Admin-only: Delete
  // ---------------------------------
  /**
   * Remove this Need after confirmation.
   * On success, navigates back to the previous page.
   * Gracefully re-enables UI on error.
   */
  remove(): void {
    if (!this.need || this.deleting) return;

    const name = this.need.name;
    const confirmed = window.confirm(
      `Are you sure you want to remove "${name}"? This cannot be undone.`
    );
    if (!confirmed) return;

    this.deleting = true;

    this.needsService.deleteNeed(name).pipe(take(1)).subscribe({
      next: () => {
        this.deleting = false;
        this.goBack();
      },
      error: () => {
        // Consider surfacing a toast/toaster message for better UX
        this.deleting = false;
      }
    });
  }
}
