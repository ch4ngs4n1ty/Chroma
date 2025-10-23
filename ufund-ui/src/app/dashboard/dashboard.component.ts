import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { NeedsService } from '../services/needs.service';
import type { Need } from '../models/needs';
import { NeedsSearchComponent } from '../needs_components/needs-search/needs-search.component';
import { ProgressService } from '../progress.service';
import { Location } from '@angular/common';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [NgFor, NgIf, RouterModule, CommonModule, NeedsSearchComponent],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  needs: Need[] = [];

  constructor(
    private needsService: NeedsService,
    private progress: ProgressService,
    private location: Location
  ) {}

  toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')         // optional
      .replace(/[^a-z0-9]+/g, '-')  // non-alphanum -> hyphen
      .replace(/^-+|-+$/g, '');     // trim hyphens
  }

  ngOnInit(): void {
    this.getNeeds();
  }

  getNeeds(): void {
    this.needsService.getNeeds().subscribe(list => (this.needs = list || []));
  }

  remember(n: Need) {
    this.progress.upsertFeature('needs', { lastFromDashboardId: n.name });
  }

  goBack(): void {
    this.location.back();
  }
}
