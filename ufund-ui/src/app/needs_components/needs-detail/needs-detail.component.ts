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
  imports: [CommonModule, FormsModule, RouterModule, NgIf],
  templateUrl: './needs-detail.component.html',
  styleUrls: ['./needs-detail.component.css']
})
export class NeedsDetailComponent {
  need: Need | undefined;
  qty = 1;

  // role observables
  isAdmin$   = this.auth.isManager$; // true for managers/admins
  isHelper$  = this.auth.isHelper$;  // true for non-admin helpers
  showAddToCart$ = this.isHelper$;   // helpers can add to cart

  adding = false;
  deleting = false;

  constructor(
    private route: ActivatedRoute,
    private needsService: NeedsService,
    private basket: BasketService,
    private auth: AuthService,
    private location: Location
  ) {}

  ngOnInit(): void {
    // Resolve either /needs/:name (exact) or /needs/:slug (pretty)
    // We try exact name first; if not found, try slug resolution
    const param = this.route.snapshot.paramMap.get('name') ?? this.route.snapshot.paramMap.get('slug');
    if (!param) return;

    // Try exact fetch; if 404, do a slug resolve from the list
    this.needsService.getNeed(param).pipe(
      take(1),
      switchMap(n => n ? of(n) : this.resolveBySlug(param))
    ).subscribe(n => this.need = n || undefined);
  }

  private toSlug(name: string): string {
    return (name || '')
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  private resolveBySlug(slug: string) {
    return this.needsService.getNeeds().pipe(
      map(list => (list || []).find(n => this.toSlug(n.name) === slug)),
      switchMap(match => match ? this.needsService.getNeed(match.name) : of(undefined))
    );
  }

  goBack(): void {
    this.location.back();
  }

  save(): void {
    if (!this.need) return;
    this.needsService.updateNeed(this.need).pipe(take(1)).subscribe(() => this.goBack());
  }

  addToCart(): void {
    if (!this.need || this.qty < 1) return;
    this.adding = true;

    this.auth.user$.pipe(take(1)).subscribe(user => {
      if (!user) { this.adding = false; return; }
      const principal = user.id ?? user.username;

      // send minimal payload: name + desired qty
      this.basket.addNeed(principal, { name: this.need!.name, currentQuantity: this.qty } as any)
        .pipe(take(1))
        .subscribe({
          next: () => { this.adding = false; },
          error: () => { this.adding = false; }
        });
    });
  }

  /** Admin-only: remove this need after confirmation */
  remove(): void {
    if (!this.need || this.deleting) return;

    const name = this.need.name;
    const confirmed = window.confirm(`Are you sure you want to remove "${name}"? This cannot be undone.`);
    if (!confirmed) return;

    this.deleting = true;
    this.needsService.deleteNeed(name).pipe(take(1)).subscribe({
      next: () => {
        this.deleting = false;
        this.goBack();
      },
      error: () => {
        // keep the user on page; optionally show a toast/message if you have one
        this.deleting = false;
      }
    });
  }
}
