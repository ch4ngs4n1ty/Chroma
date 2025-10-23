import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common'; 
import { RouterModule } from '@angular/router';
import { Location } from '@angular/common';
import { BehaviorSubject } from 'rxjs';
import { FormsModule } from '@angular/forms';

import { NeedsService } from '../services/needs.service';
import { NeedsSearchComponent } from '../needs_components/needs-search/needs-search.component';
import { ProgressService } from '../services/progress.service';
import { AuthService } from '../services/auth.service';
import type { Need } from '../models/needs';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, FormsModule, RouterModule, NeedsSearchComponent], 
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  needs: Need[] = [];

  // admin-only UI state
  isAdmin$ = this.auth.isManager$;
  // Handy synchronous snapshot for template check (checkbox column)
  isAdmin = new BehaviorSubject<boolean>(false);

  // create form model
  form = {
    name: '',
    type: 'hardware',
    cost: 0,
    requiredQuantity: 1
  };
  creating = false;

  // delete selection state
  selected = new Set<string>();
  deleting = false;

  constructor(
    private needsService: NeedsService,
    private progress: ProgressService,
    private auth: AuthService,
    private location: Location
  ) {}

  ngOnInit(): void {
    this.getNeeds();
    // keep a synchronous flag for the template’s *ngIf quick check
    this.isAdmin$.subscribe(v => this.isAdmin.next(!!v));
  }

  get allSelected(): boolean {
    return this.needs.length > 0 && this.selected.size === this.needs.length;
  }

  toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  getNeeds(): void {
    this.needsService.getNeeds().subscribe(list => {
      this.needs = list || [];
      // prune selected set if items disappeared
      const names = new Set(this.needs.map(n => n.name));
      [...this.selected].forEach(k => { if (!names.has(k)) this.selected.delete(k); });
    });
  }

  remember(n: Need) {
    this.progress.upsertFeature('needs', { lastFromDashboardId: n.name });
  }

  goBack(): void {
    this.location.back();
  }

  /** Admin: Create need */
  createNeed(): void {
    const name = (this.form.name || '').trim();
    if (!name) return;

    this.creating = true;
    const payload: Need = {
      name,
      type: this.form.type || 'hardware',
      cost: Number(this.form.cost || 0),
      currentQuantity: 0,
      requiredQuantity: Number(this.form.requiredQuantity || 1)
    };

    this.needsService.addNeed(payload).subscribe({
      next: n => {
        this.creating = false;
        this.form = { name: '', type: 'hardware', cost: 0, requiredQuantity: 1 };
        if (n) this.needs.push(n);
      },
      error: () => { this.creating = false; }
    });
  }

  /** Admin: toggle a single row selection */
  toggleSelect(name: string, checked: boolean | undefined) {
    if (!checked) this.selected.delete(name);
    else this.selected.add(name);
  }

  /** Admin: select/deselect all */
  toggleSelectAll(checked: boolean | undefined) {
    if (!checked) {
      this.selected.clear();
    } else {
      this.needs.forEach(n => this.selected.add(n.name));
    }
  }

  /** Admin: confirm + delete all selected */
  confirmDeleteSelected(): void {
    if (this.selected.size === 0) return;

    const items = [...this.selected].sort();
    const msg =
      this.selected.size === 1
        ? `Are you sure you want to remove "${items[0]}"?`
        : `Are you sure you want to remove these ${items.length} needs?\n\n- ${items.join('\n- ')}`;

    if (!window.confirm(msg)) return;

    this.deleting = true;

    // delete sequentially to keep it simple (order doesn’t matter)
    const next = () => {
      const name = items.shift();
      if (!name) {
        this.deleting = false;
        this.getNeeds();
        this.selected.clear();
        return;
      }
      this.needsService.deleteNeed(name).subscribe({
        next: () => next(),
        error: () => next() // continue even if one fails (you can toast errors if you want)
      });
    };

    next();
  }
}
