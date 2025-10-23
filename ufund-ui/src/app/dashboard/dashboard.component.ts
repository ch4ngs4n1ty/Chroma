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
  private needsService = inject(NeedsService);
  private progress = inject(ProgressService);
  private location = inject(Location);
  private auth = inject(AuthService);

  needs: Need[] = [];

  // admin visibility
  isManager$: Observable<boolean> = this.auth.isManager$;

  // add-need draft model
  draft: Partial<Need> = {
    name: '',
    type: 'hardware',
    cost: 0,
    currentQuantity: 0,
    requiredQuantity: 1,
  };

  creating = false;
  deleting = false;

  // multi-select remove support
  selected = new Set<string>();
  get allSelected(): boolean {
    return this.needs.length > 0 && this.selected.size === this.needs.length;
  }

  ngOnInit(): void {
    this.getNeeds();
  }

  getNeeds(): void {
    this.needsService.getNeeds().subscribe(list => (this.needs = list || []));
  }

  goBack(): void {
    this.location.back();
  }

  toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  // ------- Add / Create --------
  create(): void {
    const name = (this.draft.name || '').trim();
    const type = (this.draft.type || '').trim();
    const cost = Number(this.draft.cost ?? 0);
    const required = Math.max(1, Number(this.draft.requiredQuantity ?? 1));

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
        if (n) this.needs = [...this.needs, n].sort((a, b) => a.name.localeCompare(b.name));
        // reset form
        this.draft = {
          name: '',
          type: 'hardware',
          cost: 0,
          currentQuantity: 0,
          requiredQuantity: 1,
        };
        this.creating = false;
      },
      error: () => (this.creating = false),
    });
  }

  // ------- Select helpers for remove --------
  trackByName = (_: number, n: Need) => n.name;

  toggle(name: string, ev: Event) {
    const checked = (ev.target as HTMLInputElement).checked;
    checked ? this.selected.add(name) : this.selected.delete(name);
  }

  toggleAll(ev: Event) {
    const checked = (ev.target as HTMLInputElement).checked;
    this.selected.clear();
    if (checked) this.needs.forEach(n => this.selected.add(n.name));
  }

  // ------- Remove actions with confirmation --------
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
      error: () => (this.deleting = false),
    });
  }

  removeSelected() {
    const names = Array.from(this.selected);
    if (names.length === 0) return;

    const preview = names.slice(0, 5).join(', ') + (names.length > 5 ? '…' : '');
    const ok = window.confirm(
      `Are you sure you want to remove ${names.length} need(s)?\n${preview}`
    );
    if (!ok) return;

    this.deleting = true;

    // delete serially to keep it simple; you can optimize with forkJoin if desired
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
          // keep going even if one fails
          this.selected.delete(name!);
          next();
        },
      });
    };
    next();
  }
}