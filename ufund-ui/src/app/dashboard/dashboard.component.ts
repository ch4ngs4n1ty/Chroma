import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { NeedsService } from '../services/needs.service';
import type { Need } from '../models/needs';
import { NeedsSearchComponent } from '../needs_components/needs-search/needs-search.component';
import { ProgressService } from '../services/progress.service';
import { Location } from '@angular/common';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  // This component is standalone, so it imports its own dependencies
  imports: [NgFor, NgIf, RouterModule, CommonModule, NeedsSearchComponent],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {

  /** 
   * Holds the list of all "needs" (resources/items/etc.) retrieved from the backend.
   * Will be populated by `NeedsService` on component initialization.
   */
  needs: Need[] = [];

  // --- Constructor injection for required services ---
  constructor(
    private needsService: NeedsService,  // Handles fetching "needs" data from backend API
    private progress: ProgressService,   // Tracks user progress or last visited item
    private location: Location           // Angular service for navigation history
  ) {}

  /**
   * Utility method to convert a string (like a need name)
   * into a URL-friendly "slug" format.
   * Example: "Clean Water & Sanitation" → "clean-water-and-sanitation"
   */
  toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')         // Replace '&' with 'and' for readability
      .replace(/[^a-z0-9]+/g, '-')  // Replace any non-alphanumeric char with '-'
      .replace(/^-+|-+$/g, '');     // Remove leading/trailing hyphens
  }

  /**
   * Angular lifecycle hook that runs once after component creation.
   * Used here to fetch the list of needs from the backend.
   */
  ngOnInit(): void {
    this.getNeeds();
  }

  /**
   * Retrieves all available needs from the backend API via `NeedsService`
   * and updates the component's `needs` array.
   * 
   * - Uses Angular's `subscribe` for side-effects since this is a one-time fetch.
   * - Handles `null` or `undefined` response gracefully with `|| []`.
   */
  getNeeds(): void {
    this.needsService.getNeeds().subscribe(list => (this.needs = list || []));
  }

  /**
   * Stores the selected need in the user's "progress" state.
   * 
   * Example use: when a user clicks on a need from the dashboard,
   * we remember which need they came from so we can highlight it or 
   * show it again later (e.g., for navigation or analytics).
   */
  remember(n: Need) {
    this.progress.upsertFeature('needs', { lastFromDashboardId: n.name });
  }

  /**
   * Navigates back to the previous page in the browser history.
   * Useful for providing a simple "Back" button in the UI.
   */
  goBack(): void {
    this.location.back();
  }
}
