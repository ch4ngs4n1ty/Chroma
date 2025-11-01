import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { BundlesService } from '../../services/bundles.service';
import { AuthService } from '../../services/auth.service';
import { Bundle } from '../../models/bundle';
import { Location } from '@angular/common';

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

  isAdmin$ = this.auth.isManager$;

  bundles: Bundle[] = [];
  draftName = '';
  draftDescription = '';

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
    });
  }

    goBack(): void {
      this.location.back();
  }
}
