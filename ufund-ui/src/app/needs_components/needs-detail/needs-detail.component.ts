import { Component } from '@angular/core';
import { NgIf, UpperCasePipe, CommonModule, AsyncPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { Location } from '@angular/common';

import { Observable } from 'rxjs';
import { switchMap, take } from 'rxjs/operators';

import { NeedsService } from '../../services/needs.service';
import { BasketService } from '../../services/basket.service';
import { AuthService } from '../../services/auth.service';

import { Need } from '../../models/needs';

@Component({
  selector: 'app-needs-detail',
  standalone: true,
  // Standalone component: declare all dependencies here
  imports: [FormsModule, NgIf, UpperCasePipe, RouterModule, CommonModule, AsyncPipe],
  templateUrl: './needs-detail.component.html',
  styleUrls: ['./needs-detail.component.css']
})
export class NeedsDetailComponent {
  /** The need currently displayed/edited on the page (or undefined if not found). */
  need: Need | undefined;

  // --- Role-based UI streams from AuthService ---

  /** Emits true if the current user has admin/manager privileges. */
  isAdmin$: Observable<boolean>;
  /**
   * Show "Add to Cart" for helpers (non-admin logged-in users).
   * Your AuthService exposes `isHelper$` for this.
   */
  showAddToCart$: Observable<boolean>;

  /** Simple guard to prevent double-submit while "add to cart" is in-flight. */
  adding = false;

  constructor(
    private route: ActivatedRoute,   // Access route params (slug)
    private needsService: NeedsService, // CRUD for needs
    private location: Location,         // Back navigation helper
    private basket: BasketService,      // Shopping cart operations
    private auth: AuthService           // Auth/role streams + user identity
  ) {
    // Wire up role-based UI controls
    this.isAdmin$ = auth.isManager$;     // true when role === 'admin'
    this.showAddToCart$ = auth.isHelper$; // true for helpers (non-admin)
  }

  /**
   * On init: read `slug` from the URL and resolve it to a concrete Need.
   * We fetch the list to find the canonical name, then fetch the full Need.
   */
  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug')!;
    this.resolveBySlug(slug);
  }

  /**
   * Utility: convert a human-readable name into a URL-safe slug.
   * Example: "Clean Water & Sanitation" -> "clean-water-and-sanitation"
   */
  private toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')       // normalize ampersands
      .replace(/[^a-z0-9]+/g, '-')// non-alphanumerics -> hyphen
      .replace(/^-+|-+$/g, '');   // trim hyphens
  }

  /**
   * Resolve a Need by its slug:
   * 1) Fetch all needs (names are canonical keys in the backend).
   * 2) Find the item whose slugified name matches the route param.
   * 3) Fetch the full Need by its canonical name to ensure fresh data.
   */
  private resolveBySlug(slug: string): void {
    this.needsService.getNeeds().pipe(take(1)).subscribe(list => {
      const match = (list || []).find(n => this.toSlug(n.name) === slug);
      if (!match) { this.need = undefined; return; }
      this.needsService.getNeed(match.name).pipe(take(1)).subscribe(n => this.need = n || undefined);
    });
  }

  /** Navigate back using browser history. */
  goBack(): void {
    this.location.back();
  }

  /**
   * Persist edits to the current Need.
   * - Guard against undefined
   * - After successful update, navigate back
   */
  save(): void {
    if (this.need) {
      this.needsService.updateNeed(this.need).pipe(take(1)).subscribe(() => this.goBack());
    }
  }

  // --- Add-to-cart logic ---

  /** Two-way bound quantity input (template). Default to 1. */
  qty = 1;

  /**
   * Add the current Need to the user's shopping cart.
   * Steps:
   *  - Guard against missing need or double-clicks
   *  - Sanitize quantity (integer >= 1)
   *  - Get the logged-in user's id from AuthService
   *  - Call BasketService.addNeed(userId, need, qty)
   *  - Show success/failure feedback and reset state
   */
  addToCart(): void {
    if (!this.need || this.adding) return; // guard: need exists and not already submitting
    this.adding = true;

    // Capture a non-undefined Need for the async closure
    const need: Need = this.need;

    // Sanitize quantity: integer >= 1
    const qty = Math.max(1, Math.floor(Number(this.qty) || 1));

    this.auth.user$.pipe(
      take(1),
      switchMap(user => {
        // Extract a user identifier in a tolerant way
        const userId =
          (user as any)?.id ??
          (user as any)?._id ??
          (user as any)?.userId;

        if (!userId) {
          // Throwing here routes control to the `error` handler below
          throw new Error('No user id found; please log in.');
        }

        // Pass the chosen quantity to the service
        return this.basket.addNeed(userId, need, qty);
      })
    ).subscribe({
      next: () => {
        // Success UX: toast/alert + reset
        alert(`${need.name} × ${qty} added to your cart.`);
        this.adding = false;
        this.qty = 1; // reset the input
      },
      error: (err) => {
        console.error('addToCart failed', err);
        alert('Sorry, we could not add this item to your cart. Please try again.');
        this.adding = false;
      }
    });
  }
}
