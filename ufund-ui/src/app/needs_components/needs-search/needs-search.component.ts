import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Observable, Subject, of } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { NeedsService } from '../../services/needs.service';
import { RouterModule } from '@angular/router';
import { ProgressService } from '../../progress.service';
import { Need } from '../../models/needs';

@Component({
  selector: 'app-needs-search',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, RouterModule],
  templateUrl: './needs-search.component.html',
  styleUrls: ['./needs-search.component.css']
})
export class NeedsSearchComponent implements OnInit {
  needs$!: Observable<Need[]>;
  private searchTerms = new Subject<string>();

  constructor(private needsService: NeedsService, private progress: ProgressService) {}

  toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  // push search text into the stream
  search(term: string): void {
    this.searchTerms.next(term);
  }

  ngOnInit(): void {
    // restore previous term if any, and kick off a search
    const snap = this.progress.load();
    const term = snap?.features?.needs?.searchTerm as string | undefined;
    if (term) setTimeout(() => this.search(term), 0);

    this.needs$ = this.searchTerms.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap((t: string) => {
        this.progress.upsertFeature('needs', { searchTerm: t });
        return t?.trim()
          ? this.needsService.searchNeeds(t)
          : this.needsService.getNeeds(); // show all when empty
      })
    );
  }
}
