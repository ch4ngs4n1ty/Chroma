import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Observable, Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, startWith, tap } from 'rxjs/operators';
import { RouterModule } from '@angular/router';

import { NeedsService } from '../../services/needs.service';
import { ProgressService } from '../../services/progress.service';
import { Need } from '../../models/needs';

@Component({
  selector: 'app-needs-search',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, RouterModule],
  templateUrl: './needs-search.component.html',
  styleUrls: ['./needs-search.component.css']
})
export class NeedsSearchComponent implements OnInit {
  /** Stream of search results consumed by the template via |async */
  needs$!: Observable<Need[]>;

  /** Emits search terms typed by the user */
  private searchTerms = new Subject<string>();

  constructor(
    private needsService: NeedsService,
    private progress: ProgressService
  ) {}

  /** Convert a need name to a URL-friendly slug */
  toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  /** Push the search term into the stream */
  search(term: string): void {
    this.searchTerms.next(term);
  }

  ngOnInit(): void {
    // Restore previous term if any
    const snap = this.progress.load();
    const restoredTerm = (snap?.features?.needs?.searchTerm as string | undefined) ?? '';

    this.needs$ = this.searchTerms.pipe(
      // Start with the restored term (or empty) so we render immediately
      startWith(restoredTerm),
      debounceTime(300),
      distinctUntilChanged(),
      tap(term => this.progress.upsertFeature('needs', { searchTerm: term })),
      switchMap((term: string) =>
        term.trim()
          ? this.needsService.searchNeeds(term) // filtered
          : this.needsService.getNeeds()        // full list
      )
    );
  }
}
