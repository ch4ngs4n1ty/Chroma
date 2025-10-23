import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Observable, Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { Subscription } from '../../models/subscriptions';
import { SubscriptionService } from '../../services/subscriptions.service';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-subscription-search', // HTML tag <app-subscription-search>
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, RouterModule],
  templateUrl: './subscriptions-search.component.html',
  styleUrls: ['./subscriptions-search.component.css']
})
export class SubscriptionSearchComponent implements OnInit {
  subscriptions$!: Observable<Subscription[]>; // async list of search results
  private searchTerms = new Subject<string>(); // keeps user input terms

  constructor(private subscriptionService: SubscriptionService) {}

  // pushes search text into stream
  search(term: string): void {
    this.searchTerms.next(term);
  }

  // set up search logic with RxJS
  ngOnInit(): void {
    this.subscriptions$ = this.searchTerms.pipe(
      debounceTime(300), // wait 300ms before searching
      distinctUntilChanged(), // ignore same values
      switchMap((term: string) => this.subscriptionService.searchSubscriptions(term)), // call service
    );
  }
}
