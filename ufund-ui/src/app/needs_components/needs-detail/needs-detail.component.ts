import { Component } from '@angular/core';
import { NgIf, UpperCasePipe, CommonModule, AsyncPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { Location } from '@angular/common';

import { NeedsService } from '../../services/needs.service';
import { AuthService } from '../../services/auth.service';
import { Observable, combineLatest } from 'rxjs';
import { map, take } from 'rxjs/operators';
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

  // original role streams
  isAdmin$: Observable<boolean>;
   showAddToCart$: Observable<boolean>;   // user-only (non-admin)

  adding = false;

  constructor(
    private route: ActivatedRoute,
    private needsService: NeedsService,
    private location: Location,
    auth: AuthService
  ) {
    this.isAdmin$ = auth.isManager$;   // "admin" in your service
    this.showAddToCart$ = auth.isHelper$; // non-admin logged-in user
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

  goBack(): void { this.location.back(); }

  save(): void {
    if (this.need) {
      this.needsService.updateNeed(this.need).pipe(take(1)).subscribe(() => this.goBack());
    }
  }

  addToCart(): void {
    if (!this.need || this.adding) return;
    this.adding = true;

    // If your service expects a Need object, this is fine.
    // If it expects an ID instead, switch to: addToCart(this.need.id)
    this.needsService.addToCart(this.need).pipe(take(1)).subscribe({
      next: () => {
        alert(`${this.need?.name} has been added to your cart.`);
        this.adding = false;
      },
      error: (err) => {
        console.error('addToCart failed', err);
        alert('Sorry, we could not add this item to your cart. Please try again.');
        this.adding = false;
      }
    });
  }
}
