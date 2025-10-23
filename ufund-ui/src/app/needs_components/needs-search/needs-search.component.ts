import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Observable, Subject, of } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { NeedsService } from '../../services/needs.service';
import { RouterModule } from '@angular/router';
import { ProgressService } from '../../services/progress.service';
import { Need } from '../../models/needs';

@Component({
  selector: 'app-needs-search',
  standalone: true,
  // Standalone component (no NgModule): import required Angular features
  imports: [NgFor, NgIf, CommonModule, RouterModule],
  templateUrl: './needs-search.component.html',
  styleUrls: ['./needs-search.component.css']
})
export class NeedsSearchComponent implements OnInit {

  /**
   * Stream of search results.
   * The async pipe in the template subscribes automatically.
   */
  needs$!: Observable<Need[]>;

  /**
   * Subject that acts as both an observer (input from user typing)
   * and an observable (emits search terms downstream).
   */
  private searchTerms = new Subject<string>();

  constructor(
    private needsService: NeedsService, // Provides backend search + fetch
    private progress: ProgressService   // Persists UI state across reloads/navigation
  ) {}

  /**
   * Utility: convert names to slug format.
   * Useful for consistent router link generation.
   */
  toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-') // replace spaces/special chars with "-"
      .replace(/^-+|-+$/g, '');    // trim trailing hyphens
  }

  /**
   * Push the search term into the stream.
   * Called on each keystroke from the template’s (input) event.
   */
  search(term: string): void {
    this.searchTerms.next(term);
  }

  /**
   * Lifecycle hook: initialize the reactive search pipeline.
   * - Restores last search term (if stored via ProgressService)
   * - Sets up a debounced search observable stream
   */
  ngOnInit(): void {
    // --- 1️⃣ Restore previous search term if any ---
    const snap = this.progress.load();
    const term = snap?.features?.needs?.searchTerm as string | undefined;

    // Use setTimeout(…, 0) to queue the emission after Angular init
    if (term) setTimeout(() => this.search(term), 0);

    // --- 2️⃣ Build reactive search pipeline ---
    this.needs$ = this.searchTerms.pipe(
      // Wait 300ms after each keystroke before processing — avoids API spam
      debounceTime(300),

      // Ignore new term if same as previous term
      distinctUntilChanged(),

      // Switch to a new search Observable each time the term changes
      // Cancels previous ongoing HTTP request if a new term arrives
      switchMap((t: string) => {
        // Persist current search term for later restoration
        this.progress.upsertFeature('needs', { searchTerm: t });

        // If the search term is not empty → perform search
        // Otherwise → load all needs
        return t?.trim()
          ? this.needsService.searchNeeds(t)
          : this.needsService.getNeeds();
      })
    );
  }
}
