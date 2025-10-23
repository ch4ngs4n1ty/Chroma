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
  imports: [FormsModule, NgIf, UpperCasePipe, RouterModule, CommonModule, AsyncPipe],
  templateUrl: './needs-detail.component.html',
  styleUrls: ['./needs-detail.component.css']
})
export class NeedsDetailComponent {
  need: Need | undefined;

  // Role streams from your AuthService
  isAdmin$: Observable<boolean>;
  // Show Add to Cart only for non-admin, logged-in users per your AuthService
  showAddToCart$: Observable<boolean>;

  // Simple UI guard to prevent double-submit
  adding = false;

  constructor(
    private route: ActivatedRoute,
    private needsService: NeedsService,
    private location: Location,
    private basket: BasketService,
    private auth: AuthService
  ) {
    this.isAdmin$ = auth.isManager$;   // true when role === 'admin'
    this.showAddToCart$ = auth.isHelper$; // true when logged-in and NOT admin
  }

  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug')!;
    this.resolveBySlug(slug);
  }

  private toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  /**
   * Load all needs, find the one whose slug matches the URL,
   * then fetch the full object by its canonical name (server API).
   */
  private resolveBySlug(slug: string): void {
    this.needsService.getNeeds().pipe(take(1)).subscribe(list => {
      const match = (list || []).find(n => this.toSlug(n.name) === slug);
      if (!match) { this.need = undefined; return; }
      this.needsService.getNeed(match.name).pipe(take(1)).subscribe(n => this.need = n || undefined);
    });
  }

  goBack(): void {
    this.location.back();
  }

  save(): void {
    if (this.need) {
      this.needsService.updateNeed(this.need).pipe(take(1)).subscribe(() => this.goBack());
    }
  }

qty = 1;
addToCart(): void {
  if (!this.need || this.adding) return;
  this.adding = true;

  // Capture a non-undefined Need for the async closure
  const need: Need = this.need;

  // Sanitize quantity: integer >= 1
  const qty = Math.max(1, Math.floor(Number(this.qty) || 1));

  this.auth.user$.pipe(
    take(1),
    switchMap(user => {
      const userId =
        (user as any)?.id ??
        (user as any)?._id ??
        (user as any)?.userId;

      if (!userId) {
        throw new Error('No user id found; please log in.');
      }

      // Pass the chosen quantity to the service
      return this.basket.addNeed(userId, need, qty);
    })
  ).subscribe({
    next: () => {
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
