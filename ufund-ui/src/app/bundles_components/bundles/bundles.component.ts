import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { BundlesService } from '../../services/bundles.service';
import { AuthService } from '../../services/auth.service';
import { Bundle } from '../../models/bundle';
import { Location } from '@angular/common';
import { BasketService } from '../../services/basket.service';
import { NeedsService } from '../../services/needs.service';
import { Need } from '../../models/needs';
import { of, forkJoin, from, timer, Subscription } from 'rxjs';
import { take, switchMap, catchError, concatMap, toArray, finalize } from 'rxjs/operators';

@Component({
  selector: 'app-bundles',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './bundles.component.html',
  styleUrls: ['./bundles.component.css']
})
export class BundlesComponent implements OnInit {
  private api = inject(BundlesService);
  private auth = inject(AuthService);
  private location = inject(Location);
  private basket = inject(BasketService);
  private needsApi = inject(NeedsService);

  isAdmin$ = this.auth.isManager$;
  isHelper$ = this.auth.isHelper$;

  bundles: Bundle[] = [];
  draftName = '';
  draftDescription = '';
  addingId: string | null = null;
  expandedId: string | null = null;
  details = new Map<string, Need[]>();
  toast: string | null = null;
  private toastSub?: Subscription;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.getBundles().subscribe(list => (this.bundles = list ?? []));
  }

  private toSlug(name: string): string {
    return (name || '')
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  add(): void {
    const name = (this.draftName || '').trim();
    if (!name) return;

    const newBundle: Bundle = {
      id: this.toSlug(name),
      name,
      description: this.draftDescription?.trim() || undefined,
      needNames: []
    };

    this.api.addBundle(newBundle).subscribe({
      next: (created) => {
        if (created) {
          // optimistic append + refresh to reflect server state
          this.bundles = [...this.bundles, created];
          this.showToast(`Created bundle "${created.name}"`);
        }
        this.draftName = '';
        this.draftDescription = '';
        this.load();
      },
      error: () => {
        // fallback: refresh list to reflect any server changes
        this.load();
      }
    });
  }

  remove(b: Bundle): void {
    if (!b) return;
    const ok = window.confirm(`Delete bundle "${b.name}"?`);
    if (!ok) return;
    this.api.deleteBundle(b.id).subscribe(() => {
      this.bundles = this.bundles.filter(x => x.id !== b.id);
      this.showToast(`Deleted bundle "${b.name}"`);
    });
  }

  addBundle(b: Bundle): void {
    if (!b) return;
    this.addingId = b.id;
    this.auth.user$.pipe(
      take(1),
      switchMap(user => {
        if (!user) {
          this.addingId = null;
          alert('Please log in to add bundles to your cart.');
          return of(null);
        }
        const principal = (user as any).id ?? (user as any).username;
        const names = b.needNames ?? [];
        if (names.length === 0) return of(null);
        // Run adds sequentially to avoid backend race conditions
        return from(names).pipe(
          concatMap(n => this.basket.addNeed(principal, n, 1, { bundleId: b.id }).pipe(take(1), catchError(() => of(null)))) ,
          toArray(),
          finalize(() => { this.addingId = null; })
        );
      })
    ).subscribe({
      next: () => { this.showToast(`Added bundle "${b.name}" to your cart`); },
      error: () => { /* already finalized */ }
    });
  }

  viewBundle(b: Bundle): void {
    if (!b) return;
    // Toggle expand/collapse
    this.expandedId = this.expandedId === b.id ? null : b.id;
    if (!this.expandedId) return;
    // Load details on first expand
    if (this.details.has(b.id)) return;
    const names = b.needNames ?? [];
    if (names.length === 0) {
      this.details.set(b.id, []);
      return;
    }
    const lookups$ = names.map(n => this.needsApi.getNeed(n).pipe(take(1), catchError(() => of(null))));
    forkJoin(lookups$).subscribe(list => {
      const resolved = (list || []).filter(Boolean) as Need[];
      this.details.set(b.id, resolved);
    });
  }

  goBack(): void {
    this.location.back();
  }

  private showToast(msg: string) {
    this.toast = msg;
    this.toastSub?.unsubscribe();
    this.toastSub = timer(3000).subscribe(() => this.toast = null);
  }
}
