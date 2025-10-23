import { Component, OnInit, inject } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { NeedsService } from '../services/needs.service';
import type { Need } from '../models/needs';
import { NeedsSearchComponent } from '../needs_components/needs-search/needs-search.component';
import { ProgressService } from '../services/progress.service';
import { Location } from '@angular/common';
import { Observable } from 'rxjs';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  // This component is standalone, so it imports its own dependencies
  imports: [NgFor, NgIf, RouterModule, CommonModule, NeedsSearchComponent, FormsModule ],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  // -------------------------------
  // Dependency Injection (via inject())
  // Using `inject()` keeps the class more tree-shakable and testable.
  // -------------------------------
  private needsService = inject(NeedsService);   // CRUD for Need entities
  private progress = inject(ProgressService);    // (Reserved) Progress/metrics aggregation
  private location = inject(Location);           // Simple back navigation wrapper
  private auth = inject(AuthService);            // Auth state/roles

  /** Current list rendered in the dashboard table. */
  needs: Need[] = [];

  // -------------------------------
  // Permissions / Role-based UI
  // -------------------------------
  /** Emits true if the current user has "manager" privileges to create/delete */
  isManager$: Observable<boolean> = this.auth.isManager$;

  // -------------------------------
  // Create (Add Need) Form Model
  // -------------------------------
  /**
   * Scratch model for the inline "Add need" form.
   * Use `Partial<Need>` so we can initialize with defaults and validate before submit.
   */
  draft: Partial<Need> = {
    name: '',
    type: 'hardware',
    cost: 0,
    currentQuantity: 0,
    requiredQuantity: 1,
  };

  /** UI flag for the "create" button spinner/disabled state */
  creating = false;

  /** UI flag for delete actions (single or bulk) */
  deleting = false;

  // -------------------------------
  // Selection state for bulk delete
  // -------------------------------
  /** Set of selected Need names (unique key is `name`) */
  selected = new Set<string>();

  /** True when every visible row is selected */
  get allSelected(): boolean {
    return this.needs.length > 0 && this.selected.size === this.needs.length;
  }

  // -------------------------------
  // Lifecycle
  // -------------------------------
  ngOnInit(): void {
    this.getNeeds();
  }

  // -------------------------------
  // Queries / Reads
  // -------------------------------

  /**
   * Fetch all Needs and populate the grid.
   * The service returns `Need[] | null | undefined`; we normalize to [].
   */
  getNeeds(): void {
    this.needsService.getNeeds().subscribe(list => (this.needs = list || []));
  }

  /** Navigate back to previous route (history.back wrapper). */
  goBack(): void {
    this.location.back();
  }

  /**
   * Convert a display name to a URL-safe slug (for router links, ids, etc.)
   * - Lowercases
   * - Replaces & with "and"
   * - Replaces runs of non-alphanumerics with "-"
   * - Trims leading/trailing dashes
   */
  toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  // -------------------------------
  // Create / Add
  // -------------------------------

  /**
   * Validate draft and create a new Need.
   * UX notes:
   *  - Prevents negative/NaN cost.
   *  - Coerces requiredQuantity to at least 1.
   *  - Resets form on success.
   *  - Sorts list alphabetically after insertion to keep stable order.
   */
  create(): void {
    const name = (this.draft.name || '').trim();
    const type = (this.draft.type || '').trim();
    const cost = Number(this.draft.cost ?? 0);
    const required = Math.max(1, Number(this.draft.requiredQuantity ?? 1));

    // Basic front-end validation
    if (!name || !type || cost < 0 || !isFinite(cost)) return;

    const payload: Need = {
      name,
      type,
      cost,
      currentQuantity: 0,
      requiredQuantity: required,
    };

    this.creating = true;
    this.needsService.addNeed(payload).subscribe({
      next: (n) => {
        if (n) {
          // Keep list immutability and ensure deterministic sort
          this.needs = [...this.needs, n].sort((a, b) => a.name.localeCompare(b.name));
        }
        // Reset form back to defaults
        this.draft = {
          name: '',
          type: 'hardware',
          cost: 0,
          currentQuantity: 0,
          requiredQuantity: 1,
        };
        this.creating = false;
      },
      error: () => (this.creating = false), // Keep UI responsive even if backend fails
    });
  }

  // -------------------------------
  // Selection helpers (for bulk delete)
  // -------------------------------

  /** TrackBy to avoid re-rendering unchanged rows when the list updates. */
  trackByName = (_: number, n: Need) => n.name;

  /**
   * Toggle selection for a single row.
   * Uses event source to read the checkbox checked state.
   */
  toggle(name: string, ev: Event) {
    const checked = (ev.target as HTMLInputElement).checked;
    checked ? this.selected.add(name) : this.selected.delete(name);
  }

  /**
   * Select/Deselect all visible rows.
   * Clears and repopulates `selected` to reflect current `needs` list.
   */
  toggleAll(ev: Event) {
    const checked = (ev.target as HTMLInputElement).checked;
    this.selected.clear();
    if (checked) this.needs.forEach(n => this.selected.add(n.name));
  }

  // -------------------------------
  // Delete (single / bulk)
  // -------------------------------

  /**
   * Delete a single Need after user confirmation.
   * Keeps UI state consistent and removes from local array on success.
   */
  removeOne(n: Need) {
    const ok = window.confirm(`Are you sure you want to remove "${n.name}"?`);
    if (!ok) return;

    this.deleting = true;
    this.needsService.deleteNeed(n.name).subscribe({
      next: () => {
        this.needs = this.needs.filter(x => x.name !== n.name);
        this.selected.delete(n.name);
        this.deleting = false;
      },
      error: () => (this.deleting = false), // Swallow error to re-enable controls
    });
  }

  /**
   * Bulk delete selected Needs.
   * - Asks for confirmation with a short preview of the first few names.
   * - Performs deletions serially for simplicity (could be optimized with forkJoin).
   * - Continues best-effort even if a particular delete fails.
   */
  removeSelected() {
    const names = Array.from(this.selected);
    if (names.length === 0) return;

    const preview = names.slice(0, 5).join(', ') + (names.length > 5 ? '…' : '');
    const ok = window.confirm(
      `Are you sure you want to remove ${names.length} need(s)?\n${preview}`
    );
    if (!ok) return;

    this.deleting = true;

    // Serial deletion to keep logic straightforward and easy to reason about.
    // For a large list, consider batching with forkJoin and reporting partial failures.
    const next = () => {
      const name = names.shift();
      if (!name) {
        this.deleting = false;
        return;
      }
      this.needsService.deleteNeed(name).subscribe({
        next: () => {
          this.needs = this.needs.filter(x => x.name !== name);
          this.selected.delete(name);
          next();
        },
        error: () => {
          // On error, drop this name from selection and continue with the rest.
          this.selected.delete(name!);
          next();
        },
      });
    };
    next();
  }
}
