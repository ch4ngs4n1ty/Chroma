import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Observable, Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { Need } from '../needs';              // interface from need.ts / needs.ts
import { NeedsService } from '../needs.service';
import { RouterModule } from '@angular/router';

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

  constructor(private needsService: NeedsService) {}

  // push search text into the stream
  search(term: string): void {
    this.searchTerms.next(term);
  }

  ngOnInit(): void {
    this.needs$ = this.searchTerms.pipe(
      debounceTime(300),                 // wait for typing to pause
      distinctUntilChanged(),            // ignore if term didn't change
      switchMap(term => this.needsService.searchNeeds(term)) // call API
    );
  }
}
